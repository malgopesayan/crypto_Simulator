document.addEventListener('DOMContentLoaded', () => {
    // DOM Elements
    const createWalletBtn = document.getElementById('create-wallet-btn');
    const refreshAllBtn = document.getElementById('refresh-all-btn');
    const walletTableBody = document.getElementById('wallet-table-body');
    const sendTxForm = document.getElementById('send-tx-form');
    const mineBlockBtn = document.getElementById('mine-block-btn');

    const senderPublicKeyInput = document.getElementById('sender-public-key');
    const senderPrivateKeyInput = document.getElementById('sender-private-key');
    const receiverPublicKeyInput = document.getElementById('receiver-public-key');
    const amountInput = document.getElementById('amount');
    const minerKeyInput = document.getElementById('miner-key-input');

    const blockchainView = document.getElementById('blockchain-view');
    const pendingTxView = document.getElementById('pending-tx-view');

    const API_BASE_URL = ''; // Same origin, so no need for full URL

    // --- API Functions ---
    async function apiCall(endpoint, options = {}) {
        try {
            const response = await fetch(API_BASE_URL + endpoint, options);
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || `HTTP error! Status: ${response.status}`);
            }
            const contentType = response.headers.get("content-type");
            if (contentType && contentType.indexOf("application/json") !== -1) {
                return response.json();
            } else {
                return response.text();
            }
        } catch (error) {
            alert(`API Error: ${error.message}`);
            throw error;
        }
    }

    // --- Helper function to shorten keys for display ---
    function truncateKey(key, length = 10) {
        if (!key || key.length <= (length * 2) + 3) {
            return key;
        }
        return `${key.slice(0, length)}...${key.slice(-length)}`;
    }

    // --- Render Functions ---
    function renderWallets(wallets) {
        walletTableBody.innerHTML = '';
        wallets.forEach((wallet, index) => {
            const row = document.createElement('tr');

            // Store the full keys to use them for copying and tooltips
            const fullPublicKey = wallet.publicKey;
            const fullPrivateKey = wallet.privateKey;

            // Use the truncateKey function for display, and the full key for the hover-over title
            row.innerHTML = `
                <td>User ${index + 1}</td>
                <td title="${fullPublicKey}">${truncateKey(fullPublicKey)}</td>
                <td title="${fullPrivateKey}">${truncateKey(fullPrivateKey)}</td>
                <td>${wallet.balance.toFixed(2)}</td>
            `;

            // Auto-fill forms with the FULL keys
            row.addEventListener('click', () => {
                senderPublicKeyInput.value = fullPublicKey;
                senderPrivateKeyInput.value = fullPrivateKey;
                minerKeyInput.value = fullPublicKey;
            });

            // Copy the FULL public key when its cell is clicked
            row.cells[1].addEventListener('click', (event) => {
                event.stopPropagation(); // Prevents the row's main click event
                navigator.clipboard.writeText(fullPublicKey).then(() => {
                    alert('Public key copied to clipboard!');
                });
            });

            // Copy the FULL private key when its cell is clicked
            row.cells[2].addEventListener('click', (event) => {
                event.stopPropagation(); // Prevents the row's main click event
                navigator.clipboard.writeText(fullPrivateKey).then(() => {
                    alert('Private key copied to clipboard!');
                });
            });

            walletTableBody.appendChild(row);
        });
    }

    function renderJsonView(element, data) {
        element.textContent = JSON.stringify(data, null, 2);
    }

    // --- Data Fetching and Refreshing ---
    async function fetchAllData() {
        try {
            const [wallets, chain, pending] = await Promise.all([
                apiCall('/wallet/all'),
                apiCall('/blockchain'),
                apiCall('/blockchain/pending')
            ]);
            renderWallets(wallets);
            renderJsonView(blockchainView, chain);
            renderJsonView(pendingTxView, pending);
        } catch (error) {
            console.error("Failed to fetch all data:", error);
        }
    }

    async function refreshWalletsAndPending() {
        try {
            const [wallets, pending] = await Promise.all([
                apiCall('/wallet/all'),
                apiCall('/blockchain/pending')
            ]);
            renderWallets(wallets);
            renderJsonView(pendingTxView, pending);
        } catch (error) {
            console.error("Failed to refresh wallets and pending TXs:", error);
        }
    }

    // --- Event Handlers ---
    createWalletBtn.addEventListener('click', async () => {
        try {
            await apiCall('/wallet/create?initialBalance=100.0', { method: 'POST' });
            await fetchAllData();
            alert('New wallet created successfully!');
        } catch (error) {
            // Error is already alerted in apiCall
        }
    });

    refreshAllBtn.addEventListener('click', fetchAllData);

    sendTxForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const data = {
            senderPublicKey: senderPublicKeyInput.value,
            senderPrivateKey: senderPrivateKeyInput.value,
            receiverPublicKey: receiverPublicKeyInput.value,
            amount: parseFloat(amountInput.value)
        };
        try {
            await apiCall('/transaction/send', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(data)
            });
            alert('Transaction sent successfully! It is now pending.');
            sendTxForm.reset();
            await refreshWalletsAndPending();
        } catch (error) {
            // Error is already alerted in apiCall
        }
    });

    mineBlockBtn.addEventListener('click', async () => {
        const minerPublicKey = minerKeyInput.value;
        if (!minerPublicKey) {
            alert('Please provide a Miner Public Key.');
            return;
        }
        try {
            const encodedKey = encodeURIComponent(minerPublicKey);
            alert('Mining started... this may take a moment.');
            await apiCall(`/blockchain/mine?minerPublicKey=${encodedKey}`, { method: 'POST' });
            alert('Block mined successfully!');
            await fetchAllData();
        } catch (error) {
            // Error is already alerted in apiCall
        }
    });

    // --- Initial Load ---
    fetchAllData();
});