package com.svi.training.tictactoe.listener;

import com.svi.training.tictactoe.event.MoveSavedEvent;
import com.svi.training.tictactoe.event.RoomChangedEvent;
import com.svi.training.tictactoe.service.RoomService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class RoomUpdateListener {

    private static final String LOBBY_TOPIC = "/topic/rooms";
    private static final int LOBBY_SIZE = 10;

    private final SimpMessagingTemplate messagingTemplate;
    private final RoomService roomService;

    public RoomUpdateListener(SimpMessagingTemplate messagingTemplate, RoomService roomService) {
        this.messagingTemplate = messagingTemplate;
        this.roomService = roomService;
    }

    @EventListener
    public void onRoomChanged(RoomChangedEvent event) {
        sendRoom(event.code());
        messagingTemplate.convertAndSend(LOBBY_TOPIC, roomService.getRooms(0, LOBBY_SIZE));
    }

    @EventListener
    public void onMoveSaved(MoveSavedEvent event) {
        roomService.findCodeByGame(event.gameid()).ifPresent(this::sendRoom);
    }

    private void sendRoom(String code) {
        messagingTemplate.convertAndSend(LOBBY_TOPIC + "/" + code, roomService.getRoom(code));
    }
}
