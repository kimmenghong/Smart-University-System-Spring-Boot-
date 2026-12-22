#!/usr/bin/env python3
"""Export all live OpenAPI operations to Postman; does not execute application actions."""
import json
import re
import sys
from pathlib import Path
from urllib.request import urlopen

base = (sys.argv[1] if len(sys.argv) > 1 else 'http://127.0.0.1:8081').rstrip('/')
with urlopen(base + '/v3/api-docs') as response:
    spec = json.load(response)
out = Path(__file__).resolve().parent.parent / 'docs' / 'api'
out.mkdir(parents=True, exist_ok=True)
(out / 'openapi.json').write_text(json.dumps(spec, indent=2) + '\n')

def resolve(schema):
    if '$ref' in schema:
        return spec['components']['schemas'][schema['$ref'].split('/')[-1]]
    return schema

def example(schema):
    schema = resolve(schema)
    if 'example' in schema:
        return schema['example']
    if 'default' in schema:
        return schema['default']
    if schema.get('enum'):
        return schema['enum'][0]
    kind = schema.get('type')
    if kind == 'array':
        return [example(schema.get('items', {}))]
    if kind == 'object' or 'properties' in schema:
        return {k: example(v) for k, v in schema.get('properties', {}).items()}
    if kind in ('integer', 'number'):
        return 1
    if kind == 'boolean':
        return False
    return {'date': '2026-12-21', 'date-time': '2026-12-21T09:00:00', 'time': '09:00:00'}.get(schema.get('format'), '')

folders = {}
variables = {'baseUrl': base, 'username': '', 'password': '', 'csrfToken': ''}
for path, methods in sorted(spec['paths'].items()):
    for method, op in methods.items():
        if method not in ('get', 'post', 'put', 'patch', 'delete', 'head', 'options'):
            continue
        target = re.sub(r'\{([^{}]+)\}', lambda m: '{{' + m[1] + '}}', path)
        for name in re.findall(r'(?<!\{)\{([^{}]+)\}(?!\})', path):
            variables.setdefault(name, '1')
        params = methods.get('parameters', []) + op.get('parameters', [])
        query = [{'key': p['name'], 'value': str(example(p.get('schema', {}))), 'disabled': not p.get('required', False)} for p in params if p['in'] == 'query']
        request = {'method': method.upper(), 'header': [], 'url': {'raw': '{{baseUrl}}' + target, 'host': ['{{baseUrl}}'], 'path': target.lstrip('/').split('/'), 'query': query}, 'description': op.get('description', '')}
        if method not in ('get', 'head', 'options'):
            request['header'].append({'key': 'X-CSRF-TOKEN', 'value': '{{csrfToken}}'})
        content = op.get('requestBody', {}).get('content', {})
        if content:
            media = next(iter(content))
            schema = resolve(content[media].get('schema', {}))
            if media in ('application/x-www-form-urlencoded', 'multipart/form-data'):
                mode = 'urlencoded' if media == 'application/x-www-form-urlencoded' else 'formdata'
                fields = []
                for name, value in schema.get('properties', {}).items():
                    binary = value.get('format') == 'binary' or value.get('items', {}).get('format') == 'binary'
                    field = {'key': name, 'type': 'file' if binary else 'text'}
                    field['src' if binary else 'value'] = '' if binary else str(example(value))
                    fields.append(field)
                request['body'] = {'mode': mode, mode: fields}
            else:
                request['header'].append({'key': 'Content-Type', 'value': media})
                request['body'] = {'mode': 'raw', 'raw': json.dumps(example(schema), indent=2)}
        # springdoc can represent MVC form parameters as query parameters. Put them in the form body.
        if method == 'post' and 'body' not in request and query:
            request['body'] = {'mode': 'urlencoded', 'urlencoded': [{**q, 'type': 'text'} for q in query]}
            request['url']['query'] = []
        folder = op.get('tags', ['Other'])[0]
        folders.setdefault(folder, []).append({'name': method.upper() + ' ' + path, 'request': request, 'response': []})

csrf_script = ["pm.test('CSRF token returned', function () { pm.response.to.have.status(200); });", "if (pm.response.code === 200) pm.collectionVariables.set('csrfToken', pm.response.json().token);"]
def helper(name, method, path, body=None, script=None):
    request = {'method': method, 'url': '{{baseUrl}}' + path, 'header': []}
    if body:
        request['body'] = {'mode': 'urlencoded', 'urlencoded': [{'key': k, 'value': v, 'type': 'text'} for k, v in body.items()]}
        request['header'] = [{'key': 'X-CSRF-TOKEN', 'value': '{{csrfToken}}'}]
    item = {'name': name, 'request': request}
    if script:
        item['event'] = [{'listen': 'test', 'script': {'type': 'text/javascript', 'exec': script}}]
    return item

auth = [helper('1. Get CSRF token', 'GET', '/api/docs/csrf', script=csrf_script), helper('2. Login (set username and password first)', 'POST', '/login', {'username': '{{username}}', 'password': '{{password}}'}), helper('3. Refresh CSRF after login', 'GET', '/api/docs/csrf', script=csrf_script), helper('Logout', 'POST', '/logout', {'_csrf': '{{csrfToken}}'})]
collection = {'info': {'name': 'AGU Smart University — All HTTP Endpoints', 'schema': 'https://schema.getpostman.com/json/collection/v2.1.0/collection.json', 'description': 'Includes MVC HTML/form routes, JSON and downloads. Run authentication helpers in order. Keep cookies enabled. Choose IDs and valid form values before executing writes. Do not run the entire collection against real data.'}, 'variable': [{'key': k, 'value': v} for k, v in variables.items()], 'item': [{'name': '00 Authentication', 'item': auth}] + [{'name': k, 'item': v} for k, v in folders.items()]}
(out / 'AGU-Smart-University.postman_collection.json').write_text(json.dumps(collection, indent=2) + '\n')
print(f'Exported {sum(map(len, folders.values()))} operations plus authentication helpers to {out}')
