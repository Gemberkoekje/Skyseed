"""Parser for FTB Quests' SNBT files (values separated by a newline or a comma)."""
import re

WORD = re.compile(r'[A-Za-z0-9_.+\-]+')
ARRAY_TYPE = re.compile(r'[BIL];')


class _Parser:
    def __init__(self, text):
        self.text, self.pos = text, 0

    def fail(self, message):
        raise ValueError(f'{message} at line {self.text.count(chr(10), 0, self.pos) + 1}')

    def peek(self, expected):
        while self.pos < len(self.text) and self.text[self.pos] in ' \t\r\n,':
            self.pos += 1
        if self.pos >= len(self.text):
            self.fail(f'file ends where {expected} should be')
        return self.text[self.pos]

    def word(self, what):
        match = WORD.match(self.text, self.pos)
        if not match:
            self.fail(f'bad {what} {self.text[self.pos]!r}')
        self.pos = match.end()
        return match.group()

    def string(self):
        quote, out = self.text[self.pos], []
        self.pos += 1
        while self.pos < len(self.text):
            char = self.text[self.pos]
            if char == '\\':
                out.append(self.text[self.pos + 1:self.pos + 2])
                self.pos += 2
                continue
            if char == '\n':
                self.fail('newline in a string')
            self.pos += 1
            if char == quote:
                return ''.join(out)
            out.append(char)
        self.fail('string is never closed')

    def value(self):
        char = self.peek('a value')
        if char == '{':
            return self.compound()
        if char == '[':
            return self.array()
        return self.string() if char in '"\'' else self.word('value')

    def compound(self):
        out = {}
        self.pos += 1
        while self.peek('}') != '}':
            key = self.string() if self.text[self.pos] in '"\'' else self.word('key')
            if self.peek(':') != ':':
                self.fail(f'no : after {key}')
            self.pos += 1
            if key in out:
                self.fail(f'duplicate key {key}')
            out[key] = self.value()
        self.pos += 1
        return out

    def array(self):
        out = []
        self.pos += 1
        typed = ARRAY_TYPE.match(self.text, self.pos)
        self.pos = typed.end() if typed else self.pos
        while self.peek(']') != ']':
            out.append(self.value())
        self.pos += 1
        return out


def loads(text):
    """Parses one SNBT document. Every number, boolean and bare word stays a string."""
    parser = _Parser(text)
    value = parser.value()
    if parser.text[parser.pos:].strip(' \t\r\n,'):
        parser.fail('text after the end')
    return value
