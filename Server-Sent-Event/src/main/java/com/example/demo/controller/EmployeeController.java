package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Employee;
import com.example.demo.serviceimpl.EmployeeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("employee")
@RequiredArgsConstructor
public class EmployeeController {

	private final EmployeeService employeeService;

	@PutMapping("/{id}/salary")
	public ResponseEntity<Employee> updateSalary(@PathVariable Long id, @RequestParam Double salary) {
		Employee updated = employeeService.updateEmployee(id, salary);

		return ResponseEntity.ok(updated);
	}
}
