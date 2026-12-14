"""exteraGram-style settings items (shim)."""

import yundygram


class Header:
    def __init__(self, text):
        self.text = text

    def _yg_field(self):
        return yundygram.header(self.text)


class Divider:
    def __init__(self, text=None):
        self.text = text

    def _yg_field(self):
        return yundygram.info(self.text or "")


class Switch:
    def __init__(self, key, text, default=False, subtext=None, icon=None, on_change=None, **kw):
        self.key, self.text, self.default, self.subtext, self.on_change = key, text, default, subtext, on_change

    def _yg_field(self):
        return yundygram.switch(self.key, self.text, self.default, self.subtext)


class Input:
    def __init__(self, key, text, default="", subtext=None, icon=None, on_change=None, **kw):
        self.key, self.text, self.default, self.subtext, self.on_change = key, text, default, subtext, on_change

    def _yg_field(self):
        return yundygram.text(self.key, self.text, self.default, self.subtext)


class Text:
    def __init__(self, text, icon=None, accent=False, red=False, on_click=None, **kw):
        self.text, self.on_click = text, on_click
        self._yg_key = "text_" + str(text)

    def _yg_field(self):
        if self.on_click:
            return yundygram.action(self._yg_key, self.text)
        return yundygram.info(self.text)
