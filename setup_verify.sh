#!/bin/bash

# E-Commerce Marketplace - Setup & Configuration Guide
# Run this script to verify your setup

echo ""
echo "╔══════════════════════════════════════════════════════════════╗"
echo "║  E-Commerce Marketplace - Setup Verification Tool           ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

# Color codes
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check Java Installation
echo "🔍 Checking Java Installation..."
if command -v java &> /dev/null; then
    java_version=$(java -version 2>&1 | grep -oP 'version "\K[^"]*')
    echo -e "${GREEN}✓${NC} Java found: $java_version"
else
    echo -e "${RED}✗${NC} Java not found. Install Java 11+ first."
    exit 1
fi

echo ""

# Check javac Installation
echo "🔍 Checking Java Compiler..."
if command -v javac &> /dev/null; then
    echo -e "${GREEN}✓${NC} Java compiler found"
else
    echo -e "${RED}✗${NC} Java compiler not found. Install Java JDK."
    exit 1
fi

echo ""

# Check MySQL Installation
echo "🔍 Checking MySQL Installation..."
if command -v mysql &> /dev/null; then
    mysql_version=$(mysql --version)
    echo -e "${GREEN}✓${NC} MySQL found: $mysql_version"
else
    echo -e "${YELLOW}⚠${NC} MySQL client not found. Install MySQL first."
    exit 1
fi

echo ""

# Check MySQL Server
echo "🔍 Checking MySQL Server..."
if mysql -u root -e "SELECT 1;" &>/dev/null; then
    echo -e "${GREEN}✓${NC} MySQL server is running"
else
    echo -e "${YELLOW}⚠${NC} MySQL server not responding"
    echo "   Start MySQL: sudo service mysql start"
fi

echo ""

# Check project files
echo "🔍 Checking Project Files..."

required_files=(
    "src/DBConnection.java"
    "src/UserService.java"
    "src/ProductService.java"
    "src/CartService.java"
    "src/OrderService.java"
    "src/Chatbot.java"
    "src/WebController.java"
    "src/Main.java"
    "resources/templates/index.html"
    "resources/static/style.css"
    "resources/static/script.js"
    "database_schema.sql"
)

all_files_found=true
for file in "${required_files[@]}"; do
    if [ -f "$file" ]; then
        echo -e "${GREEN}✓${NC} $file"
    else
        echo -e "${RED}✗${NC} $file"
        all_files_found=false
    fi
done

echo ""

# Check directories
echo "🔍 Checking Directories..."
if [ -d "bin" ]; then
    echo -e "${GREEN}✓${NC} bin/ directory found"
else
    echo -e "${YELLOW}⚠${NC} bin/ directory not found (will be created during build)"
fi

if [ -d "lib" ]; then
    echo -e "${GREEN}✓${NC} lib/ directory found"
    
    # Check for required libraries
    echo ""
    echo "   Checking libraries..."
    if [ -f "lib/mysql-connector-java-8.0.33.jar" ] || [ -f "lib/mysql-connector-java-*.jar" ]; then
        echo -e "   ${GREEN}✓${NC} MySQL JDBC driver found"
    else
        echo -e "   ${YELLOW}⚠${NC} MySQL JDBC driver not found"
        echo "      Download from: https://dev.mysql.com/downloads/connector/j/"
    fi
    
    if [ -f "lib/json-20210307.jar" ] || [ -f "lib/json-*.jar" ]; then
        echo -e "   ${GREEN}✓${NC} JSON library found"
    else
        echo -e "   ${YELLOW}⚠${NC} JSON library not found"
        echo "      Download from: https://github.com/stleary/JSON-java"
    fi
else
    echo -e "${RED}✗${NC} lib/ directory not found"
    echo "   Run: mkdir lib"
fi

echo ""

# Check if database exists
echo "🔍 Checking Database..."
if mysql -u root -e "USE ecommerce_db;" &>/dev/null; then
    table_count=$(mysql -u root ecommerce_db -e "SHOW TABLES;" 2>/dev/null | wc -l)
    echo -e "${GREEN}✓${NC} Database 'ecommerce_db' exists with $((table_count-1)) tables"
else
    echo -e "${YELLOW}⚠${NC} Database 'ecommerce_db' not found"
    echo "   Run: mysql -u root -p < database_schema.sql"
fi

echo ""
echo "╔══════════════════════════════════════════════════════════════╗"
echo "║  Setup Summary                                              ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""

if [ "$all_files_found" = true ]; then
    echo -e "${GREEN}✓ All project files present${NC}"
else
    echo -e "${RED}✗ Some project files missing${NC}"
fi

echo ""
echo "📋 Next Steps:"
echo ""
echo "1. Setup Database:"
echo "   $ mysql -u root -p < database_schema.sql"
echo ""
echo "2. Configure Connection (if needed):"
echo "   Edit: src/DBConnection.java"
echo "   Set: DB_USER and DB_PASSWORD"
echo ""
echo "3. Build Project:"
echo "   $ chmod +x build.sh"
echo "   $ ./build.sh"
echo ""
echo "4. Run Application:"
echo "   $ chmod +x run.sh"
echo "   $ ./run.sh"
echo ""
echo "5. Access Application:"
echo "   Open: http://localhost:8080/"
echo ""
echo "╔══════════════════════════════════════════════════════════════╗"
echo "║  Demo Credentials                                           ║"
echo "╚══════════════════════════════════════════════════════════════╝"
echo ""
echo "Customer:"
echo "  Username: john_customer"
echo "  Password: pass123"
echo ""
echo "Seller:"
echo "  Username: seller_amit"
echo "  Password: seller123"
echo ""
