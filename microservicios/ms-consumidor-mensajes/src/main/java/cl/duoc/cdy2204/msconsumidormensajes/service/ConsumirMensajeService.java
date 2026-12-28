package cl.duoc.cdy2204.msconsumidormensajes.service;

import java.io.IOException;

import org.springframework.amqp.core.Message;

import com.rabbitmq.client.Channel;

public interface ConsumirMensajeService {

	void recibirMensaje(Message mensaje);

	void recibirMensajeConAckManual(Message mensaje, Channel canal) throws IOException;

	String obtenerUltimoMensaje();
}
