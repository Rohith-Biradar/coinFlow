#!/bin/bash

# Base URLs
AUTH_URL="http://localhost:8081/auth"
WALLET_URL="http://localhost:8082/wallet"
TX_URL="http://localhost:8083/transactions"

echo "==========================================="
echo "   CoinFlow System Demo"
echo "==========================================="

# 1. Health Check
echo -e "\n[1] Checking Auth Service Health..."
curl -s "$AUTH_URL/health"
echo ""

# 2. Register Users
echo -e "\n[2] Registering User Alice..."
curl -s -X POST "$AUTH_URL/register" \
  -H "Content-Type: application/json" \
  -d '{"username": "alice", "password": "password"}' | jq
echo ""

echo -e "\n[2] Registering User Bob..."
curl -s -X POST "$AUTH_URL/register" \
  -H "Content-Type: application/json" \
  -d '{"username": "bob", "password": "password"}' | jq
echo ""

# 3. Login
echo -e "\n[3] Logging in as Alice..."
TOKEN_A=$(curl -s -X POST "$AUTH_URL/login" \
  -H "Content-Type: application/json" \
  -d '{"username": "alice", "password": "password"}' | jq -r .token)
echo "Token A: ${TOKEN_A:0:20}..."

# 4. Create Wallets (Assuming IDs 1 and 2 for simplicity in this fresh run)
# In a real app, we'd extract ID from login response or token
echo -e "\n[4] Creating Wallets..."
curl -s -X POST "$WALLET_URL/1/create"
echo ""
curl -s -X POST "$WALLET_URL/2/create"
echo ""

# 5. Deposit to Alice
echo -e "\n[5] Depositing \$1000 to Alice's Wallet..."
curl -s -X POST "$WALLET_URL/1/deposit?amount=1000"
echo ""

# 6. Check Initial Balances
echo -e "\n[6] Initial Balances:"
echo "Alice: $(curl -s "$WALLET_URL/1" | jq .balance)"
echo "Bob:   $(curl -s "$WALLET_URL/2" | jq .balance)"

# 7. Initiate Transaction
echo -e "\n[7] Sending \$100 from Alice to Bob..."
RAW_RESPONSE=$(curl -s -X POST "$TX_URL" \
  -H "Content-Type: application/json" \
  -d '{
    "senderUserId": 1,
    "receiverUserId": 2,
    "amount": 100,
    "idempotencyKey": "demo-key-'"$(date +%s)"'"
  }')
echo "Raw Response: $RAW_RESPONSE"
TX_ID=$(echo "$RAW_RESPONSE" | jq -r .id)
echo "Transaction Initiated. ID: $TX_ID"

# 8. Wait for SAGA to complete (Polling)
echo -e "\n[8] Waiting for Async SAGA processing..."
MAX_RETRIES=20
COUNT=0
TX_STATUS="CREATED"

while [ "$TX_STATUS" != "COMPLETED" ] && [ "$TX_STATUS" != "FAILED" ] && [ "$TX_STATUS" != "FRAUD_REJECTED" ] && [ $COUNT -lt $MAX_RETRIES ]; do
  sleep 1
  TX_STATUS=$(curl -s "$TX_URL/$TX_ID" | jq -r .status)
  echo "  Status: $TX_STATUS"
  COUNT=$((COUNT+1))
done

if [ "$TX_STATUS" != "COMPLETED" ]; then
  echo "Transaction did not complete successfully. Final Status: $TX_STATUS"
else
  echo "Transaction Completed Successfully!"
fi

# 9. Check Final Balances
echo -e "\n[9] Final Balances:"
echo "Alice: $(curl -s "$WALLET_URL/1" | jq .balance)"
echo "Bob:   $(curl -s "$WALLET_URL/2" | jq .balance)"

echo -e "\n==========================================="
echo "   Demo Complete"
echo "==========================================="
