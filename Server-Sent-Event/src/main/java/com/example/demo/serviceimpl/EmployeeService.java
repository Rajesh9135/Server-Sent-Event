package com.example.demo.serviceimpl;

import org.springframework.stereotype.Service;

import com.example.demo.model.Employee;
import com.example.demo.model.repo.EmployeeRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeService {

	private final SseNotificationService sseService;
	private final EmployeeRepo employeeRepo;
	
	public Employee updateEmployee(Long id,Double salary) {
		Employee emp = employeeRepo.findById(id).orElseThrow(() -> new RuntimeException("Not found"));
		emp.setSalary(salary);
		Employee saved = employeeRepo.save(emp);

		// 🔥 SEND EVENT IMMEDIATELY
		sseService.notifyClients(saved);

		return saved;
	}
}
