package com.sky.websocket;

import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket
 */
@Component
@ServerEndpoint("/ws/{sid}")
public class WebSocketServer {
    private static Map<String, Session> sessionsMap = new HashMap<>();

    /**
     * 成功建立连接调用
     * @param session
     * @param sid
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid){
        System.out.println("客户端"+ sid + "建立了连接");
        sessionsMap.put(sid, session);
    }

    /**
     * 客户端发来消息执行方法
     * @param message
     */
    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid ){
        System.out.println("客户端" + sid +"发来消息"+ message);
    }

    /**
     * 断开连接执行方法
     * @param sid
     */
    @OnClose
    public void onClose(@PathParam("sid") String sid){
        System.out.println("客户端"+ sid + "连接关闭");
        sessionsMap.remove(sid);
    }

    /**
     * 服务端群发
     * @param message
     */
    public void sendMessageToAll(String message){
        Collection<Session> sessions = sessionsMap.values();
        for(Session session : sessions){
            try {
                //服务器向客户端发送消息
                session.getBasicRemote().sendText(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
