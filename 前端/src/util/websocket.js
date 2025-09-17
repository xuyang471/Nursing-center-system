import { ref } from "vue";

const socket = ref(null);
const messageHandlers = new Set();

export function useWebSocket(userId) {
  const connect = () => {
    if (socket.value) return;
    if (!userId) {
      console.error("userId is undefined or null");
      return;
    }
    // 构建包含 userId 的握手 URL
    const wsUrl = new URL(`ws://localhost:9000/ws/messages`);
    wsUrl.searchParams.append("userId", userId);

    socket.value = new WebSocket(wsUrl.href);

    socket.value.onopen = () => {
      console.log("WebSocket连接成功");
      console.log("userId", userId);
    };

    socket.value.onmessage = (event) => {
      const message = event.data;
      messageHandlers.forEach((handler) => handler(message));
    };

    socket.value.onerror = (error) => {
      console.error("WebSocket错误:", error);
    };

    socket.value.onclose = () => {
      console.log("WebSocket连接关闭");
      socket.value = null;
      // 5秒后重连
      setTimeout(connect, 5000);
    };
  };

  const disconnect = () => {
    if (socket.value) {
      socket.value.close();
      socket.value = null;
    }
  };

  const addMessageHandler = (handler) => {
    messageHandlers.add(handler);
  };

  const removeMessageHandler = (handler) => {
    messageHandlers.delete(handler);
  };

  return {
    connect,
    disconnect,
    addMessageHandler,
    removeMessageHandler,
  };
}
