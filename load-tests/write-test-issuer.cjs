const {createServer} = require('node:http');
const {generateKeyPairSync, sign} = require('node:crypto');
const {writeFileSync} = require('node:fs');

const {publicKey, privateKey} = generateKeyPairSync('rsa', {modulusLength: 2048});
const key = {...publicKey.export({format: 'jwk'}), kid: 'perf', alg: 'RS256', use: 'sig'};
const encode = value => Buffer.from(JSON.stringify(value)).toString('base64url');
const now = Math.floor(Date.now() / 1000);
const claims = {iss: process.env.ISSUER, aud: 'qaryati-perf', sub: 'load-test-editor',
    roles: ['EDITOR'], iat: now, exp: now + 1200};
const body = encode({alg: key.alg, kid: key.kid, typ: 'JWT'}) + '.' + encode(claims);
const token = body + '.' + sign('RSA-SHA256', Buffer.from(body), privateKey).toString('base64url');
writeFileSync(process.env.TOKEN_FILE || '/tmp/editor-token', token, {mode: 0o600});

createServer((request, response) => {
    if (request.url !== '/jwks') {
        response.writeHead(404).end();
        return;
    }
    response.writeHead(200, {'Content-Type': 'application/json'}).end(JSON.stringify({keys: [key]}));
}).listen(Number(process.env.PORT || 8080));
