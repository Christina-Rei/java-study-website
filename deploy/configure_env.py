"""以原子替换方式更新 systemd EnvironmentFile。仅由部署脚本从受信目录调用。"""
import getpass
import os
import re
import secrets
import sys
import tempfile
from pathlib import Path

DEFAULTS = {
    'SERVER_ADDRESS': '127.0.0.1', 'KB_IMPORT_ENABLED': 'false',
    'DEEPSEEK_MODEL': 'deepseek-flash', 'AI_WEB_ENABLED': 'true',
    'AI_DAILY_LIMIT': '20', 'AI_PER_MINUTE': '5', 'AI_SITE_PER_MINUTE': '15',
    'AI_DAILY_BUDGET': '5', 'AI_MONTHLY_BUDGET': '50',
    'AI_MAX_OUTPUT': '4096', 'AI_WEB_RESERVE_TOKENS': '64000',
    'AI_HIT_PRICE': '0.04', 'AI_MISS_PRICE': '2', 'AI_OUTPUT_PRICE': '8',
}


def quote(value):
    if any(c in value for c in '\r\n\0'):
        raise ValueError('配置值不能包含换行或空字符')
    return '"' + value.replace('\\', '\\\\').replace('"', '\\"') + '"'


def prompt(name, label, optional=False):
    if name in os.environ:
        return os.environ[name]
    if sys.stdin.isatty():
        return getpass.getpass(label)
    if optional:
        return ''
    raise SystemExit('非交互部署需要设置 ' + name)


def update(path, mode):
    if mode not in ('deploy', '--rotate-key', '--disable-ai'):
        raise SystemExit('参数仅支持 --rotate-key 或 --disable-ai')
    if path.is_symlink():
        raise SystemExit('环境文件不能是符号链接')
    old = path.read_text(encoding='utf-8') if path.exists() else ''
    lines = old.splitlines()
    fields = {}
    for i, line in enumerate(lines):
        match = re.match(r'^\s*(\w+)\s*=', line)
        if match:
            fields.setdefault(match[1], []).append(i)

    def set_value(name, value):
        line = name + '=' + quote(value)
        if name in fields:
            for i in fields[name]:
                lines[i] = line
        else:
            lines.append(line)

    if 'DB_USERNAME' not in fields:
        set_value('DB_USERNAME', os.environ.get('DB_USERNAME') or 'zhixue')
    if 'DB_PASSWORD' not in fields:
        password = prompt('DB_PASSWORD', 'MySQL 密码（隐藏输入） ')
        if not password:
            raise SystemExit('数据库密码不能为空')
        set_value('DB_PASSWORD', password)
    if 'JWT_SECRET' not in fields:
        set_value('JWT_SECRET', os.environ.get('JWT_SECRET') or secrets.token_hex(32))
    if mode == '--disable-ai':
        set_value('DEEPSEEK_API_KEY', '')
    elif 'DEEPSEEK_API_KEY' not in fields or mode == '--rotate-key':
        key = prompt('DEEPSEEK_API_KEY', 'DeepSeek API Key（隐藏输入，首次可回车使用站内资料） ', mode == 'deploy').strip()
        if (key or mode == '--rotate-key') and not re.fullmatch(r'sk-[A-Za-z0-9_-]{16,200}', key):
            raise SystemExit('密钥为空或格式错误，原配置保持不变')
        if key:
            for i in fields.get('DEEPSEEK_BASE_URL', []):
                if lines[i].split('=', 1)[1].strip().strip("'\"").rstrip('/') != 'https://api.deepseek.com':
                    raise SystemExit('请先核实并改回官方 DeepSeek 地址，再设置密钥')
        set_value('DEEPSEEK_API_KEY', key)
    for name, value in DEFAULTS.items():
        if name not in fields:
            set_value(name, os.environ.get(name, value))
    new = '\n'.join(lines) + '\n'
    if new == old:
        path.chmod(0o600)
        return
    with tempfile.NamedTemporaryFile(mode='w', dir=path.parent, encoding='utf-8', delete=False) as out:
        temp = Path(out.name)
        try:
            out.write(new)
            out.flush()
            os.fsync(out.fileno())
            out.close()
            temp.chmod(0o600)
            os.replace(temp, path)
        finally:
            if temp.exists():
                temp.unlink()


if __name__ == '__main__':
    os.umask(0o077)
    update(Path('/opt/java-zhixue/backend/env'), sys.argv[1] if len(sys.argv) > 1 else 'deploy')
