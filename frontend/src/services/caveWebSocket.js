class CaveWebSocketService {
  constructor() {
    this.ws = null;
    this.connected = false;
    this.pendingRequests = new Map();
    this.requestId = 0;
    this.eventListeners = new Map();
  }

  connect() {
    if (this.ws && this.connected) return Promise.resolve();

    return new Promise((resolve, reject) => {
      try {
        this.ws = new WebSocket('ws://localhost:8080/DragonInformationSystem-1.0-SNAPSHOT/ws/caves');

        this.ws.onopen = () => {
          console.log('Cave WebSocket connected');
          this.connected = true;
          resolve();
        };

        this.ws.onmessage = (event) => {
          try {
            const data = JSON.parse(event.data);
            this.handleMessage(data);
          } catch (e) {
            console.error('Error parsing Cave WebSocket message:', e);
          }
        };

        this.ws.onclose = () => {
          console.log('Cave WebSocket disconnected');
          this.connected = false;
        };

        this.ws.onerror = (error) => {
          console.error('Cave WebSocket error:', error);
          reject(error);
        };
      } catch (e) {
        reject(e);
      }
    });
  }

  disconnect() {
    if (this.ws) {
      this.ws.close();
      this.ws = null;
      this.connected = false;
    }
  }

  sendRequest(action, data = {}) {
    return new Promise(async (resolve, reject) => {
      if (!this.connected) {
        await this.connect();
      }

      const requestId = (++this.requestId).toString();
      const request = {
        action,
        data,
        requestId
      };

      this.pendingRequests.set(requestId, { resolve, reject });

      try {
        this.ws.send(JSON.stringify(request));
      } catch (e) {
        this.pendingRequests.delete(requestId);
        reject(e);
      }
    });
  }

  handleMessage(message) {
    // Handle notifications (real-time updates)
    if (message.type === 'NOTIFICATION') {
      this.emit('notification', message);
      return;
    }

    // Handle responses to requests
    if (message.type === 'RESPONSE') {
      const pending = this.pendingRequests.get(message.requestId);
      if (pending) {
        this.pendingRequests.delete(message.requestId);
        if (message.success) {
          pending.resolve(message.data);
        } else {
          pending.reject(new Error(message.message));
        }
      }
      return;
    }

    // Handle errors
    if (message.type === 'ERROR') {
      console.error('Cave WebSocket error:', message.message);
      return;
    }

    console.log('Unhandled Cave WebSocket message:', message);
  }

  on(event, callback) {
    if (!this.eventListeners.has(event)) {
      this.eventListeners.set(event, []);
    }
    this.eventListeners.get(event).push(callback);
  }

  off(event, callback) {
    const listeners = this.eventListeners.get(event);
    if (listeners) {
      const index = listeners.indexOf(callback);
      if (index > -1) {
        listeners.splice(index, 1);
      }
    }
  }

  emit(event, data) {
    const listeners = this.eventListeners.get(event);
    if (listeners) {
      listeners.forEach(callback => callback(data));
    }
  }
}

const caveWsService = new CaveWebSocketService();

// Cave operations
export const fetchCaves = () => caveWsService.sendRequest('GET_ALL_CAVES');
export const fetchCave = (id) => caveWsService.sendRequest('GET_CAVE', { id });
export const createCave = (cave) => caveWsService.sendRequest('CREATE_CAVE', cave);
export const updateCave = (cave) => caveWsService.sendRequest('UPDATE_CAVE', cave);
export const deleteCave = (id) => caveWsService.sendRequest('DELETE_CAVE', { id });

// WebSocket management
export const connectCaveWebSocket = () => caveWsService.connect();
export const disconnectCaveWebSocket = () => caveWsService.disconnect();
export const onCaveWebSocketNotification = (callback) => caveWsService.on('notification', callback);
export const offCaveWebSocketNotification = (callback) => caveWsService.off('notification', callback);

// Export the service instance for advanced usage
export { caveWsService };