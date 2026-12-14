# YundyGram Plugin SDK (API v1)

Плагин — один файл `.py` (или `.plugin`) на Python 3.12. Установка: Настройки → YundyGram → Плагины → «Установить из файла».
После установки плагин выключен; при включении показываются его разрешения.

## Метаданные (читаются без запуска кода)
```python
__id__ = "my_plugin"          # обязательно, [A-Za-z][A-Za-z0-9_-]{1,63}
__name__ = "My plugin"
__description__ = "What it does"
__author__ = "you"
__version__ = "1.0"
__api_version__ = 1           # другая версия не загрузится
__permissions__ = ["messages.outgoing"]
```

## Разрешения
| Разрешение | Что даёт |
|---|---|
| `messages.outgoing` | вызов `on_send_message` для ваших исходящих текстов |
| `network` | импорт `socket`, `ssl`, `urllib`, `http` |
| `full_access` | импорт `java`/`ctypes` = полный доступ к приложению. Пользователь видит красное предупреждение |

Без `full_access` импорт `java`, `ctypes`, `com`, `chaquopy` запрещён. Это защита от случайного/небрежного кода, **не песочница**.

## API
```python
from yundygram import Plugin, header, info, switch, text, action

class MyPlugin(Plugin):
    def on_load(self): ...                 # плагин включён / приложение запущено
    def on_unload(self): ...
    def on_send_message(self, text, dialog_id):
        return text                        # новый текст, тот же, или None = отменить отправку
    def settings(self):                    # нативный экран настроек
        return [header("Title"), switch("key", "Switch", False), text("k2", "Text", ""), action("go", "Button"), info("note")]
    def on_setting_changed(self, key, value): ...   # value — строка ("true"/"false" для switch)
    def on_action(self, key): ...

    # помощники
    self.get(key, default)   # тип по default (bool/int/str)
    self.set(key, value)
    self.log(msg)            # Плагины → Журнал выполнения
    self.toast(msg)
```
- Исключения в хуках ловятся и пишутся в журнал; сообщение отправляется без изменений.
- Хук `on_send_message` вызывается в UI-потоке: держите его быстрым (>300 мс пишется в журнал).
- Если приложение дважды упало при загрузке плагинов — включается безопасный режим.

## exteraGram-стиль (экспериментально)
Поддерживается частично: `base_plugin.BasePlugin` (`on_plugin_load`, `create_settings` с `ui.settings.Header/Switch/Input/Text/Divider`,
`get_setting/set_setting`, `add_on_send_message_hook` + `on_send_message_hook` → `HookResult`), `ui.bulletin.BulletinHelper`, `android_utils.log`.
Хуки Java-методов (`hook_method`), `client_utils`, прямые Java-классы — **не поддерживаются**. Совместимость не гарантируется.

## Примеры
См. `examples/`.
