class WebSocketService {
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
        this.ws = new WebSocket('ws://localhost:58280/backend-1.0-SNAPSHOT/ws/dragons');

        this.ws.onopen = () => {
          console.log('DragonWebSocket connected');
          this.connected = true;
          resolve();
        };

        this.ws.onmessage = (event) => {
          try {
            const data = JSON.parse(event.data);
            this.handleMessage(data);
          } catch (e) {
            console.error('Error parsing WebSocket message:', e);
          }
        };

        this.ws.onclose = () => {
          console.log('WebSocket disconnected');
          this.connected = false;
        };

        this.ws.onerror = (error) => {
          console.error('WebSocket error:', error);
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

      console.log(request.data);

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
      const pending = this.pendingRequests.get(message.requestId);
      if (pending) {
        this.pendingRequests.delete(message.requestId);
        pending.reject(new Error(message.message));
      } else {
        console.error('WebSocket error:', message.message);
      }
      return;
    }

    console.log('Unhandled WebSocket message:', message);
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

const wsService = new WebSocketService();

// Dragon operations
export const fetchCaves = () => wsService.sendRequest('GET_ALL_CAVES');
export const fetchHeads = () => wsService.sendRequest('GET_ALL_HEADS');
export const fetchCoordinates = () => wsService.sendRequest('GET_ALL_COORDINATES');
export const fetchDragons = () => wsService.sendRequest('GET_ALL_DRAGONS');
export const fetchDragon = (id) => wsService.sendRequest('GET_DRAGON', { id });
export const createDragon = (dragon) => wsService.sendRequest('CREATE_DRAGON', dragon);
export const updateDragon = (dragon) => wsService.sendRequest('UPDATE_DRAGON', dragon);
export const deleteDragon = (id) => wsService.sendRequest('DELETE_DRAGON', { id });
export const deleteDragonsByColor = (color) => wsService.sendRequest('DELETE_COLOR', { color });
export const fetchHistory = (username) => wsService.sendRequest('GET_HISTORY', { username });
export const uploadDragons = (payload) => wsService.sendRequest('UPLOAD_DRAGONS', payload);

// WebSocket management
export const connectWebSocket = () => wsService.connect();
export const disconnectWebSocket = () => wsService.disconnect();
export const onWebSocketNotification = (callback) => wsService.on('notification', callback);
export const offWebSocketNotification = (callback) => wsService.off('notification', callback);

// Export the service instance for advanced usage
export { wsService };
