package be.kdg.platform.platformcorebackend.player.adapter.out.messageQueue;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "game_message_queue_configuration", schema = "platform_core_player")
@Getter
@Setter
@NoArgsConstructor
public class GameMessageQueueConfigurationJpaEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID gameId;

    @Column(nullable = false)
    private String inboundChannel;

    @Column(nullable = false)
    private String outboundChannel;
}