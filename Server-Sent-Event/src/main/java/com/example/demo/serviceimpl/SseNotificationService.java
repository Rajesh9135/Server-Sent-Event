package com.example.demo.serviceimpl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.example.demo.model.TransactionModel;

@Service
public class SseNotificationService {

	private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

	public SseEmitter addEmitter() {
		SseEmitter emitter = new SseEmitter(0L); // no timeout
		emitters.add(emitter);

		emitter.onCompletion(() -> emitters.remove(emitter));
		emitter.onTimeout(() -> emitters.remove(emitter));
		emitter.onError(e -> emitters.remove(emitter));

		return emitter;
	}

	public <T> void notifyClients(T data) {
		List<SseEmitter> deadEmitters = new ArrayList<>();

		for (SseEmitter emitter : emitters) {
			try {
				emitter.send(SseEmitter.event().name("update").data(data));
			} catch (IOException e) {
				deadEmitters.add(emitter);
			}
		}

		emitters.removeAll(deadEmitters);
	}

}
