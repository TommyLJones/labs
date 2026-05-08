#!/usr/bin/env bash
set -euo pipefail

# Find all directories containing a pom.xml and iterate

find . -name "pom.xml" -exec dirname {} \; | while read -r dir; do
  (
    echo "===================================================="
    echo "Processing project in: $dir"
    echo "===================================================="
    cd "$dir"

    # Final Step: Clean and Verify project
    mvn clean verify

)
done
