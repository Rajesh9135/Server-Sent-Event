package com.example.demo.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.example.demo.model.TransactionModel;
import com.example.demo.model.repo.TransactionModelRepo;
import com.example.demo.serviceimpl.SseNotificationService;
import com.example.demo.serviceimpl.TransactionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("transaction")
@RequiredArgsConstructor
public class TransactionController {

	private final TransactionService transactionService;

	private final TransactionModelRepo transactionModelRepo;

	private final SseNotificationService sseNotificationService;

	private final List<SseEmitter> emitters = new ArrayList<>();

	@PostMapping("v1/save")
	public ResponseEntity<TransactionModel> saveTransaction(@RequestBody TransactionModel model) {
		return new ResponseEntity<TransactionModel>(transactionService.saveTransactionModel(model), HttpStatus.CREATED);
	}

	@PostMapping("v1/update")
	public ResponseEntity<TransactionModel> updateTransaction(@RequestBody TransactionModel model) {
		return new ResponseEntity<TransactionModel>(transactionService.updateTransaction(model), HttpStatus.OK);
	}

	@GetMapping("/v2/transactions/sse")
	public SseEmitter streamTransactionsV2() {
		return sseNotificationService.addEmitter();
	}

	@PutMapping("/{id}/status")
	public ResponseEntity<TransactionModel> updateTransactionStatus(@PathVariable Long id,
			@RequestParam String status) {
		TransactionModel updated = transactionService.updateTransactionStatus(id, status);

		return ResponseEntity.ok(updated);
	}

	@GetMapping("/v1/transactions/sse")
	public SseEmitter streamTransactions() {
		SseEmitter emitter = new SseEmitter(3600000L); // Set a timeout (60 seconds)
		emitters.add(emitter);
		System.out.println("Emitter added: " + emitter.hashCode());

		emitter.onCompletion(() -> {
			emitters.remove(emitter);
			System.out.println("Emitter completed: " + emitter.hashCode());
		});

		emitter.onTimeout(() -> {
			emitters.remove(emitter);
			System.out.println("Emitter timed out: " + emitter.hashCode());
		});

		return emitter;
	}

//	@Scheduled(fixedRate = 5000) // Run every 5 seconds
	public void checkTransactions() {
		List<TransactionModel> successfulTransactions = transactionModelRepo.findByTransactionStatus("SUCCESS");
		System.out.println("Checking transactions...");
		if (!successfulTransactions.isEmpty()) {
			notifyClients(successfulTransactions);
		}
	}

	private void notifyClients(List<TransactionModel> transactions) {
		List<SseEmitter> deadEmitters = new ArrayList<>();

		emitters.forEach(emitter -> {
			try {
				emitter.send(SseEmitter.event().name("transaction-update").data(transactions)); // Send the updated
																								// transaction list
			} catch (IOException e) {
				deadEmitters.add(emitter); // Mark emitter for removal
				System.out.println("Failed to send event to emitter: " + emitter.hashCode());
			}
		});

		emitters.removeAll(deadEmitters);
		System.out.println("Removed " + deadEmitters.size() + " dead emitters.");
	}

}
