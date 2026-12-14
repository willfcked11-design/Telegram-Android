"""YundyGram plugin API v1.

A plugin is a single .py/.plugin file with metadata at the top:

    __id__ = "my_plugin"
    __name__ = "My plugin"
    __description__ = "What it does"
    __author__ = "you"
    __version__ = "1.0"
    __api_version__ = 1
    __permissions__ = ["messages.outgoing"]

    from yundygram import Plugin, switch

    class MyPlugin(Plugin):
        def settings(self):
            return [switch("upper", "UPPERCASE outgoing messages", False)]

        def on_send_message(self, text, dialog_id):
            return text.upper() if self.get("upper", False) else text
"""

API_VERSION = 1

_bridge = None  # set by yundygram_host.init()


def header(title):
    return {"type": "header", "title": str(title)}


def info(title):
    return {"type": "info", "title": str(title)}


def switch(key, title, default=False, subtitle=None):
    return {"type": "switch", "key": key, "title": str(title), "default": bool(default), "subtitle": subtitle}


def text(key, title, default="", subtitle=None):
    return {"type": "text", "key": key, "title": str(title), "default": str(default), "subtitle": subtitle}


def action(key, title, subtitle=None):
    return {"type": "action", "key": key, "title": str(title), "subtitle": subtitle}


class Plugin:
    """Base class. Override what you need."""

    id = None

    # --- lifecycle ---
    def on_load(self):
        pass

    def on_unload(self):
        pass

    # --- hooks (need permissions) ---
    def on_send_message(self, text, dialog_id):
        """'messages.outgoing'. Return new text, the same text, or None to cancel sending."""
        return text

    # --- settings screen ---
    def settings(self):
        return []

    def on_setting_changed(self, key, value):
        pass

    def on_action(self, key):
        pass

    # --- helpers ---
    def get(self, key, default=None):
        v = _bridge.getSetting(self.id, key)
        if v is None:
            return default
        v = str(v)
        if isinstance(default, bool):
            return v == "true"
        if isinstance(default, int) and not isinstance(default, bool):
            try:
                return int(v)
            except ValueError:
                return default
        return v

    def set(self, key, value):
        if isinstance(value, bool):
            value = "true" if value else "false"
        _bridge.setSetting(self.id, key, str(value))

    def log(self, msg):
        _bridge.log(self.id, str(msg))

    def toast(self, msg):
        _bridge.toast(str(msg))
