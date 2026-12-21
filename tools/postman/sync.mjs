import Converter from 'openapi-to-postmanv2';

const API_KEY = process.env.POSTMAN_CONNECT_KEY;
const WORKSPACE_ID = process.env.POSTMAN_WORKSPACE_ID;
const DOCS_URL = process.env.API_DOCS_URL ?? 'http://localhost:8080/v3/api-docs';
const BASE_URL = process.env.API_BASE_URL ?? 'http://localhost:8080';
const COLLECTION_NAME = process.env.POSTMAN_COLLECTION_NAME ?? 'TicketHub API';
const POSTMAN_API = 'https://api.getpostman.com';

if (!API_KEY || !WORKSPACE_ID) {
    console.error('Missing POSTMAN_CONNECT_KEY or POSTMAN_WORKSPACE_ID in .env');
    process.exit(1);
}

async function postman(path, options = {}) {
    const response = await fetch(`${POSTMAN_API}${path}`, {
        ...options,
        headers: { 'X-Api-Key': API_KEY, 'Content-Type': 'application/json' },
    });
    const body = await response.json();
    if (!response.ok) {
        throw new Error(`Postman API ${response.status}: ${JSON.stringify(body.error ?? body)}`);
    }
    return body;
}

async function fetchSpec() {
    const response = await fetch(DOCS_URL);
    if (!response.ok) {
        throw new Error(`Cannot read ${DOCS_URL} (${response.status}). Is the app running?`);
    }
    return response.json();
}

function convert(spec) {
    const options = {
        requestParametersResolution: 'Example',
        exampleParametersResolution: 'Example',
        folderStrategy: 'Tags',
    };
    return new Promise((resolve, reject) => {
        Converter.convert({ type: 'json', data: spec }, options, (error, result) => {
            if (error) return reject(error);
            if (!result.result) return reject(new Error(result.reason));
            resolve(result.output[0].data);
        });
    });
}

function countOperations(spec) {
    return Object.values(spec.paths ?? {})
        .reduce((total, methods) => total + Object.keys(methods).length, 0);
}

const spec = await fetchSpec();
const collection = await convert(spec);
collection.info.name = COLLECTION_NAME;
collection.variable = [{ key: 'baseUrl', value: BASE_URL }];

const { collections } = await postman(`/collections?workspace=${WORKSPACE_ID}`);
const existing = collections.find((c) => c.name === COLLECTION_NAME);

if (existing) {
    await postman(`/collections/${existing.uid}`, {
        method: 'PUT',
        body: JSON.stringify({ collection }),
    });
    console.log(`Updated "${COLLECTION_NAME}" with ${countOperations(spec)} endpoints`);
} else {
    await postman(`/collections?workspace=${WORKSPACE_ID}`, {
        method: 'POST',
        body: JSON.stringify({ collection }),
    });
    console.log(`Created "${COLLECTION_NAME}" with ${countOperations(spec)} endpoints`);
}