#!/usr/bin/env bash
# Sesión 5: ejecuta la colección con Newman (necesita Node.js)
# Primera vez:  npm install -g newman
newman run postman/VetCan.postman_collection.json -e postman/VetCan.postman_environment.json \
  -r cli,json --reporter-json-export postman/resultados.json
