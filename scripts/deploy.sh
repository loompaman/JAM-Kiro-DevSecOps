#!/bin/bash

# VULNERABILITY: No input validation
if [ -z "$1" ]; then
    echo "Usage: $0 <environment>"
    exit 1
fi

ENVIRONMENT=$1

# VULNERABILITY: Hardcoded credentials in deployment script
DB_PASSWORD="BankAdmin2024!@#$"
API_KEY="sk-live_1234567890abcdef"
ADMIN_PASSWORD="AdminPassword123!"

# VULNERABILITY: Credentials logged in plain text
echo "Deploying to $ENVIRONMENT with DB password: $DB_PASSWORD"

# VULNERABILITY: No secure credential management
export DB_PASSWORD=$DB_PASSWORD
export API_SECRET_KEY=$API_KEY
export ADMIN_PASSWORD=$ADMIN_PASSWORD

# VULNERABILITY: Running with elevated privileges
sudo docker-compose down
sudo docker-compose up -d

# VULNERABILITY: No deployment verification
echo "Deployment completed"

# COMPLIANCE ISSUE: No audit trail of deployments
# VULNERABILITY: Sensitive information in logs
echo "$(date): Deployed banking app to $ENVIRONMENT" >> /var/log/deployments.log
echo "Database: prod-db-server.bank.com" >> /var/log/deployments.log
echo "Admin user: bank_admin" >> /var/log/deployments.log

# VULNERABILITY: Backup script with insecure practices
if [ "$ENVIRONMENT" = "production" ]; then
    # VULNERABILITY: Database backup without encryption
    mysqldump -h prod-db-server.bank.com -u root -p$DB_PASSWORD banking_production > /tmp/backup.sql
    
    # VULNERABILITY: Storing backup in insecure location
    cp /tmp/backup.sql /var/backups/banking_backup_$(date +%Y%m%d).sql
    
    # VULNERABILITY: Setting insecure permissions on backup
    chmod 644 /var/backups/banking_backup_*.sql
fi