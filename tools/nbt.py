"""Minimal NBT reader/writer (gzip, big-endian) for structure templates."""
import gzip, struct

TAG_END, TAG_BYTE, TAG_SHORT, TAG_INT, TAG_LONG, TAG_FLOAT, TAG_DOUBLE, TAG_BYTE_ARRAY, TAG_STRING, TAG_LIST, TAG_COMPOUND, TAG_INT_ARRAY, TAG_LONG_ARRAY = range(13)


class Byte(int): pass
class Short(int): pass
class Int(int): pass
class Long(int): pass
class Float(float): pass
class Double(float): pass
class IntArray(list): pass
class List(list):
    def __init__(self, tag, items=()):
        super().__init__(items); self.tag = tag


# ---------- reading ----------
def _read(buf, pos, tag):
    if tag == TAG_BYTE: return Byte(struct.unpack_from(">b", buf, pos)[0]), pos + 1
    if tag == TAG_SHORT: return Short(struct.unpack_from(">h", buf, pos)[0]), pos + 2
    if tag == TAG_INT: return Int(struct.unpack_from(">i", buf, pos)[0]), pos + 4
    if tag == TAG_LONG: return Long(struct.unpack_from(">q", buf, pos)[0]), pos + 8
    if tag == TAG_FLOAT: return Float(struct.unpack_from(">f", buf, pos)[0]), pos + 4
    if tag == TAG_DOUBLE: return Double(struct.unpack_from(">d", buf, pos)[0]), pos + 8
    if tag == TAG_STRING:
        n = struct.unpack_from(">H", buf, pos)[0]; pos += 2
        return buf[pos:pos + n].decode("utf-8"), pos + n
    if tag == TAG_LIST:
        t = buf[pos]; n = struct.unpack_from(">i", buf, pos + 1)[0]; pos += 5
        out = List(t)
        for _ in range(n):
            v, pos = _read(buf, pos, t); out.append(v)
        return out, pos
    if tag == TAG_COMPOUND:
        out = {}
        while True:
            t = buf[pos]; pos += 1
            if t == TAG_END: return out, pos
            n = struct.unpack_from(">H", buf, pos)[0]; pos += 2
            name = buf[pos:pos + n].decode("utf-8"); pos += n
            out[name], pos = _read(buf, pos, t)
    if tag in (TAG_BYTE_ARRAY, TAG_INT_ARRAY, TAG_LONG_ARRAY):
        n = struct.unpack_from(">i", buf, pos)[0]; pos += 4
        fmt, size = {TAG_BYTE_ARRAY: ("b", 1), TAG_INT_ARRAY: ("i", 4), TAG_LONG_ARRAY: ("q", 8)}[tag]
        return ("array", tag, list(struct.unpack_from(">%d%s" % (n, fmt), buf, pos))), pos + n * size
    raise ValueError(tag)


def load(path):
    buf = gzip.open(path).read()
    assert buf[0] == TAG_COMPOUND
    n = struct.unpack_from(">H", buf, 1)[0]
    v, _ = _read(buf, 3 + n, TAG_COMPOUND)
    return v


# ---------- writing ----------
def _tag_of(v):
    if isinstance(v, IntArray): return TAG_INT_ARRAY
    if isinstance(v, Byte) or isinstance(v, bool): return TAG_BYTE
    if isinstance(v, Short): return TAG_SHORT
    if isinstance(v, Long): return TAG_LONG
    if isinstance(v, Float): return TAG_FLOAT
    if isinstance(v, Double): return TAG_DOUBLE
    if isinstance(v, int): return TAG_INT
    if isinstance(v, float): return TAG_DOUBLE
    if isinstance(v, str): return TAG_STRING
    if isinstance(v, List): return TAG_LIST
    if isinstance(v, dict): return TAG_COMPOUND
    raise TypeError(type(v))


def _write(out, v, tag):
    if tag == TAG_BYTE: out += struct.pack(">b", int(v))
    elif tag == TAG_SHORT: out += struct.pack(">h", v)
    elif tag == TAG_INT: out += struct.pack(">i", v)
    elif tag == TAG_LONG: out += struct.pack(">q", v)
    elif tag == TAG_FLOAT: out += struct.pack(">f", v)
    elif tag == TAG_DOUBLE: out += struct.pack(">d", v)
    elif tag == TAG_INT_ARRAY:
        out += struct.pack(">i", len(v)) + struct.pack(">%di" % len(v), *v)
    elif tag == TAG_STRING:
        b = v.encode("utf-8"); out += struct.pack(">H", len(b)) + b
    elif tag == TAG_LIST:
        t = v.tag if v else (v.tag or TAG_END)
        out += struct.pack(">bi", t if v else v.tag, len(v))
        for item in v: _write(out, item, t)
    elif tag == TAG_COMPOUND:
        for k, item in v.items():
            t = _tag_of(item)
            kb = k.encode("utf-8")
            out += struct.pack(">bH", t, len(kb)) + kb
            _write(out, item, t)
        out += b"\x00"


def save(path, root):
    out = bytearray(b"\x0a\x00\x00")
    _write(out, root, TAG_COMPOUND)
    with gzip.open(path, "wb") as f:
        f.write(bytes(out))
