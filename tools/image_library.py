"""Build or search the private local index of project image paths."""
import argparse
import collections
import os
from pathlib import Path
import re
import sqlite3
import stat

PROJECT = Path(__file__).resolve().parents[1]
DEFAULT_ROOT = PROJECT.parents[2]
LIBRARY = PROJECT / ".local/image-library"
FORMATS = set("png apng jpg jpeg jfif jpe gif webp svg svgz ico cur bmp dib tiff tif avif heic heif jxl jp2 psd psb ai eps dng raw cr2 nef arw icns tga exr hdr dds ktx ktx2 ppm pgm pbm qoi ora xcf kra".split())
GENERATED = set(".git node_modules vendor .venv venv site-packages build dist target .next .gradle caches .cache pods obj bin intermediates .yarn".split())
PRIVATE = re.compile(r"d.u.n.s|\bein\b|passport|licen[cs]e.?card|tax.?id|seed.?phrase|recovery.?phrase|identity.?card|private.?key", re.I)

def build(root):
    LIBRARY.mkdir(parents=True, exist_ok=True)
    tmp = LIBRARY / "inventory.next.sqlite"
    tmp.unlink(missing_ok=True)
    db = sqlite3.connect(tmp)
    db.execute("create table images(path text primary key, folder text, ext text, kind text)")
    db.execute("create table omissions(path text, reason text)")
    count = 0
    def omit(path, reason):
        db.execute("insert into omissions values (?,?)", (os.path.relpath(path, root), reason))
    def error(exc):
        omit(exc.filename, str(exc.strerror))
    for directory, children, files in os.walk(root, onerror=error, followlinks=False):
        for child in children[:]:
            p = Path(directory, child)
            try:
                skip = p == LIBRARY or (getattr(p.lstat(), "st_file_attributes", 0) & stat.FILE_ATTRIBUTE_REPARSE_POINT)
            except OSError as exc:
                error(exc)
                skip = True
            if skip:
                children.remove(child)
                if p != LIBRARY:
                    omit(p, "Directory link or reparse point")
        rel = Path(directory).relative_to(root)
        generated = any(part.lower() in GENERATED for part in rel.parts)
        rows = []
        for file in files:
            ext = file.rsplit(".", 1)[-1].lower() if "." in file else ""
            if ext not in FORMATS:
                continue
            path = (rel / file).as_posix()
            kind = "review privately" if PRIVATE.search(path.replace("_", " ")) else "dependency/build" if generated else "project"
            rows.append((path, rel.parts[0] if rel.parts else ".", ext, kind))
        db.executemany("insert into images values (?,?,?,?)", rows)
        count += len(rows)
    db.execute("create index by_kind on images(kind)")
    db.execute("create table metadata(root text, scanned_at text)")
    db.execute("insert into metadata values (?,datetime('now'))", (str(root),))
    db.commit()
    for row in db.execute("select kind,count(*) from images group by kind"):
        print(*row)
    print("Total", count, "omission records", db.execute("select count(*) from omissions").fetchone()[0])
    db.close()
    tmp.replace(LIBRARY / "inventory.sqlite")

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=DEFAULT_ROOT)
    parser.add_argument("--search")
    parser.add_argument("--all", action="store_true", help="Include private-review and build paths in search")
    parser.add_argument("--limit", type=int, default=30)
    args = parser.parse_args()
    if args.search is None:
        root = args.root.resolve(strict=True)
        build(root)
    else:
        with sqlite3.connect((LIBRARY / "inventory.sqlite").as_uri() + "?mode=ro", uri=True) as db:
            root = Path(db.execute("select root from metadata").fetchone()[0])
            for (path,) in db.execute("select path from images where instr(lower(path),lower(?)) > 0 and (? or kind='project') order by length(path),path limit ?", (args.search,args.all,args.limit)):
                print(root / path)
