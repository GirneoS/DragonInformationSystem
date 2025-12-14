class PersonWebSocketService {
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
        this.ws = new WebSocket('ws://localhost:58280/backend-1.0-SNAPSHOT/ws/persons');

        this.ws.onopen = () => {
          console.log('Person WebSocket connected');
          this.connected = true;
          resolve();
        };

        this.ws.onmessage = (event) => {
          try {
            const data = JSON.parse(event.data);
            this.handleMessage(data);
          } catch (e) {
            console.error('Error parsing Person WebSocket message:', e);
          }
        };

        this.ws.onclose = () => {
          console.log('Person WebSocket disconnected');
          this.connected = false;
        };

        this.ws.onerror = (error) => {
          console.error('Person WebSocket error:', error);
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
      console.error('Person WebSocket error:', message.message);
      return;
    }

    console.log('Unhandled Person WebSocket message:', message);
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

const personWsService = new PersonWebSocketService();

// Person operations
export const fetchPersons = () => personWsService.sendRequest('GET_ALL_PERSONS');
export const fetchPerson = (id) => personWsService.sendRequest('GET_PERSON', { id });
export const createPerson = (person) => personWsService.sendRequest('CREATE_PERSON', person);
export const updatePerson = (person) => personWsService.sendRequest('UPDATE_PERSON', person);
export const deletePerson = (id) => personWsService.sendRequest('DELETE_PERSON', { id });
export const createKillersTeam = (persons) => personWsService.sendRequest('CREATE_KILLERS_TEAM', { killers: persons });
export const fetchLocations = () => personWsService.sendRequest('GET_ALL_LOCATIONS');

// WebSocket management
export const connectPersonWebSocket = () => personWsService.connect();
export const disconnectPersonWebSocket = () => personWsService.disconnect();
export const onPersonWebSocketNotification = (callback) => personWsService.on('notification', callback);
export const offPersonWebSocketNotification = (callback) => personWsService.off('notification', callback);

// Export the service instance for advanced usage
export { personWsService };
