package com.example.demo.serviceimpl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.model.TransactionModel;
import com.example.demo.model.repo.TransactionModelRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {

	private final TransactionModelRepo transactionModelRepo;

	private final SseNotificationService sseService;

	public TransactionModel saveTransactionModel(TransactionModel transactionModel) {
		return transactionModelRepo.saveAndFlush(transactionModel);
	}

	public TransactionModel updateTransaction(TransactionModel transactionModel) {
		TransactionModel model = transactionModelRepo.findByIdOrderByIdDesc(transactionModel.getId());
		model.setAmount(transactionModel.getAmount());
		model.setTransactionStatus(transactionModel.getTransactionStatus());
		model.setUsername(transactionModel.getUsername());
		transactionModelRepo.save(model);
		return model;
	}

	@Transactional
	public TransactionModel updateTransactionStatus(Long id, String status) {
		TransactionModel tx = transactionModelRepo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));

		tx.setTransactionStatus(status);
		TransactionModel saved = transactionModelRepo.save(tx);

		// 🔥 SEND EVENT IMMEDIATELY
		sseService.notifyClients(saved);

		return saved;
	}
}
