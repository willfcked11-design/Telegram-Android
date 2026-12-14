"""Plugin loader used by the app (not importable by plugins)."""

import builtins
import json
import traceback
import types

import yundygram

_bridge = None
_plugins = {}   # id -> instance
_meta = {}      # id -> {"permissions": [...]}
_errors = {}    # id -> str

# Not a security sandbox: it stops plugins from casually reaching app internals.
_BLOCKED = {"java", "ctypes", "_ctypes", "com", "chaquopy", "yundygram_host"}
_NETWORK = {"socket", "_socket", "ssl", "_ssl", "urllib", "http", "requests", "ftplib", "smtplib"}


def init(bridge):
    global _bridge
    _bridge = bridge
    yundygram._bridge = bridge


def _restricted_import(perms):
    real = builtins.__import__

    def _imp(name, globals=None, locals=None, fromlist=(), level=0):
        root = name.split(".")[0]
        if level == 0:
            if root in _BLOCKED and "full_access" not in perms:
                raise ImportError("module '%s' needs the full_access permission" % root)
            if root in _NETWORK and "network" not in perms and "full_access" not in perms:
                raise ImportError("module '%s' needs the network permission" % root)
        return real(name, globals, locals, fromlist, level)
    return _imp


def load(plugin_id, path, perms_json):
    perms = json.loads(perms_json)
    unload(plugin_id)
    try:
        with open(path, "r", encoding="utf-8") as f:
            src = f.read()
        mod = types.ModuleType("ygplugin_" + plugin_id)
        mod.__file__ = path
        b = dict(builtins.__dict__)
        b["__import__"] = _restricted_import(perms)
        mod.__dict__["__builtins__"] = b
        exec(compile(src, path, "exec"), mod.__dict__)
        cls = None
        for v in list(mod.__dict__.values()):
            if isinstance(v, type) and issubclass(v, yundygram.Plugin) and v is not yundygram.Plugin \
                    and v.__module__ == mod.__name__:
                cls = v
        if cls is None:
            raise RuntimeError("no Plugin subclass found")
        inst = cls()
        inst.id = plugin_id
        _plugins[plugin_id] = inst
        _meta[plugin_id] = {"permissions": perms}
        _errors.pop(plugin_id, None)
        inst.on_load()
        _bridge.log(plugin_id, "loaded")
        return None
    except BaseException as e:
        _plugins.pop(plugin_id, None)
        err = "%s: %s" % (type(e).__name__, e)
        _errors[plugin_id] = err
        _bridge.log(plugin_id, "load failed: " + err + "\n" + traceback.format_exc(limit=4))
        return err


def unload(plugin_id):
    inst = _plugins.pop(plugin_id, None)
    if inst is not None:
        try:
            inst.on_unload()
        except BaseException as e:
            _bridge.log(plugin_id, "on_unload failed: %s" % e)


def is_loaded(plugin_id):
    return plugin_id in _plugins


def error(plugin_id):
    return _errors.get(plugin_id)


def _call(plugin_id, fn, *args):
    try:
        return fn(*args), None
    except BaseException as e:
        msg = "%s: %s" % (type(e).__name__, e)
        _bridge.log(plugin_id, fn.__name__ + " failed: " + msg + "\n" + traceback.format_exc(limit=4))
        return None, msg


def fields(plugin_id):
    inst = _plugins.get(plugin_id)
    if inst is None:
        return "[]"
    res, err = _call(plugin_id, inst.settings)
    out = []
    for f in res or []:
        f = dict(f)
        if f.get("type") in ("switch", "text"):
            f["value"] = str(inst.get(f["key"], f.get("default")))
            if f["type"] == "switch":
                f["value"] = "true" if inst.get(f["key"], bool(f.get("default"))) else "false"
        out.append(f)
    if err:
        out.append({"type": "info", "title": "settings() failed: " + err})
    return json.dumps(out)


def on_field(plugin_id, key, value):
    inst = _plugins.get(plugin_id)
    if inst is None:
        return
    if value is None:
        _call(plugin_id, inst.on_action, key)
    else:
        inst.set(key, value)
        _call(plugin_id, inst.on_setting_changed, key, value)


def on_send(account, dialog_id, text):
    for pid, inst in list(_plugins.items()):
        if "messages.outgoing" not in _meta.get(pid, {}).get("permissions", []):
            continue
        res, err = _call(pid, inst.on_send_message, text, dialog_id)
        if err:
            continue
        if res is None:
            _bridge.log(pid, "cancelled an outgoing message")
            return None
        text = str(res)
    return text
