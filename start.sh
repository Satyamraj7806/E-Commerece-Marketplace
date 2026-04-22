#!/bin/bash
cd "$(dirname "$0")"
java -cp "src:lib/mysql-connector-j-8.0.33.jar" Main "$@"
