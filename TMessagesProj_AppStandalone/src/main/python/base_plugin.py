"""Minimal exteraGram-style shim (experimental, not a compatibility promise).

Supported: BasePlugin.on_plugin_load/on_plugin_unload, create_settings() with ui.settings
Header/Switch/Input/Divider/Text, get_setting/set_setting, add_on_send_message_hook +
on_send_message_hook(account, params) returning HookResult. Java method hooks are NOT supported.
"""

from yundygram import Plugin


class HookStrategy:
    DEFAULT = 0
    CANCEL = 1
    MODIFY = 2
    MODIFY_FINAL = 3


class HookResult:
    def __init__(self, strategy=HookStrategy.DEFAULT, params=None, request=None, update=None, updates=None):
        self.strategy = strategy
        self.params = params
        self.request = request


class _SendParams:
    def __init__(self, message, peer):
        self.message = message
        self.peer = peer
        self.caption = None


class BasePlugin(Plugin):
    _yg_send_hook = False

    def on_plugin_load(self):
        pass

    def on_plugin_unload(self):
        pass

    def on_load(self):
        self.on_plugin_load()

    def on_unload(self):
        self.on_plugin_unload()

    def add_on_send_message_hook(self, priority=0):
        self._yg_send_hook = True

    def remove_on_send_message_hook(self):
        self._yg_send_hook = False

    def on_send_message_hook(self, account, params):
        return HookResult()

    def on_send_message(self, text, dialog_id):
        if not self._yg_send_hook:
            return text
        params = _SendParams(text, dialog_id)
        res = self.on_send_message_hook(0, params)
        if res is None:
            return text
        if res.strategy == HookStrategy.CANCEL:
            return None
        if res.strategy in (HookStrategy.MODIFY, HookStrategy.MODIFY_FINAL) and res.params is not None:
            return res.params.message
        return text

    def get_setting(self, key, default=None):
        return self.get(key, default)

    def set_setting(self, key, value, reload_settings=False):
        self.set(key, value)

    def create_settings(self):
        return []

    def settings(self):
        out = []
        for item in self.create_settings() or []:
            conv = getattr(item, "_yg_field", None)
            if conv:
                out.append(conv())
        return out

    def on_setting_changed(self, key, value):
        for item in self.create_settings() or []:
            if getattr(item, "key", None) == key and getattr(item, "on_change", None):
                v = value == "true" if isinstance(getattr(item, "default", None), bool) else value
                item.on_change(v)

    def on_action(self, key):
        for item in self.create_settings() or []:
            if getattr(item, "_yg_key", None) == key and getattr(item, "on_click", None):
                item.on_click(None)
