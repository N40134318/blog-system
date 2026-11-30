"""Check the public edge without treating Cloudflare challenges as app failures."""
import json
import os
from email.parser import Parser
from pathlib import Path
import subprocess
import tempfile
import time

HOST = 'https://dev.rainstorm.space'
PATHS = ('/', '/api/posts', '/projects', '/api/projects')


def classify(path, status, headers, body):
    if status == 403 and headers.get('cf-mitigated') == 'challenge':
        return 'challenge'
    if status != 200:
        raise RuntimeError(f'HTTP {status}')
    if path.startswith('/api/'):
        data = json.loads(body)
        if data.get('code') != 200 or not isinstance(data.get('data'), dict) or 'list' not in data['data']:
            raise RuntimeError('Unexpected API result')
    elif b'<html' not in body.lower():
        raise RuntimeError('Expected HTML page')
    return 'passed'


def check(path):
    for attempt in range(3):
        try:
            with tempfile.TemporaryDirectory() as temporary:
                header_file = Path(temporary) / 'headers'
                body_file = Path(temporary) / 'body'
                result = subprocess.run(['curl', '--silent', '--show-error', '--connect-timeout', '5',
                    '--max-time', '15', '--dump-header', str(header_file), '--output', str(body_file),
                    '--write-out', '%{http_code}', HOST + path], check=True, capture_output=True, text=True)
                status = int(result.stdout)
                blocks = header_file.read_text().strip().split('\n\n')
                parsed = Parser().parsestr(blocks[-1].split('\n', 1)[1])
                headers = {key.lower(): value for key, value in parsed.items()}
                body = body_file.read_bytes()
            print(f'{path}: HTTP {status}; cf-mitigated={headers.get("cf-mitigated", "none")}; Ray ID={headers.get("cf-ray", "none")}')
            if status in (502, 503, 504) and attempt < 2:
                time.sleep(3)
                continue
            return classify(path, status, headers, body), headers.get('cf-ray', 'none')
        except subprocess.CalledProcessError:
            if attempt == 2:
                raise
            time.sleep(3)


def main():
    rows = []
    errors = []
    for path in PATHS:
        try:
            state, ray = check(path)
            rows.append(f'| `{path}` | {state} | `{ray}` |')
            if state == 'challenge':
                print(f'::warning::{path}: Cloudflare challenge; browser validation still required. Ray ID: {ray}')
            else:
                print(f'{path}: public HTTP and response passed; Ray ID: {ray}')
        except Exception as error:
            errors.append(f'{path}: {error}')
            rows.append(f'| `{path}` | failed | - |')
    summary = '# Public edge verification\n\nApplication deployment has a separate mandatory origin health check.\n\n'
    summary += '| Path | Result | Ray ID |\n| --- | --- | --- |\n' + '\n'.join(rows)
    summary += '\n\n`challenge` means NOT publicly verified from this runner; no challenge was solved or protection changed.\n'
    if os.environ.get('GITHUB_STEP_SUMMARY'):
        with Path(os.environ['GITHUB_STEP_SUMMARY']).open('a', encoding='utf-8') as target:
            target.write(summary)
    if errors:
        raise RuntimeError('; '.join(errors))


if __name__ == '__main__':
    main()
