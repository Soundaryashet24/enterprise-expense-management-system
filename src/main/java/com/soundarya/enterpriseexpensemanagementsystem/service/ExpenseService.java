
package com.soundarya.enterpriseexpensemanagementsystem.service;

import com.soundarya.enterpriseexpensemanagementsystem.dto.ExpenseRequestDTO;
import com.soundarya.enterpriseexpensemanagementsystem.dto.ExpenseResponseDTO;
import com.soundarya.enterpriseexpensemanagementsystem.entity.Employee;
import com.soundarya.enterpriseexpensemanagementsystem.entity.Expense;
import com.soundarya.enterpriseexpensemanagementsystem.entity.ExpenseStatus;
import com.soundarya.enterpriseexpensemanagementsystem.exception.EmployeeNotFoundException;
import com.soundarya.enterpriseexpensemanagementsystem.exception.ExpenseNotFoundException;
import com.soundarya.enterpriseexpensemanagementsystem.repository.EmployeeRepository;
import com.soundarya.enterpriseexpensemanagementsystem.repository.ExpenseRepository;
import com.soundarya.enterpriseexpensemanagementsystem.security.ExpenseAccess;
import com.soundarya.enterpriseexpensemanagementsystem.entity.ExpenseStatus;
import com.soundarya.enterpriseexpensemanagementsystem.specification.ExpenseSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
@Service
public class ExpenseService {
    private static final Logger logger =
            LoggerFactory.getLogger(ExpenseService.class);
    private final ExpenseRepository expenseRepository;
    private final EmployeeRepository employeeRepository;
    private final ExpenseAccess expenseAccess;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            EmployeeRepository employeeRepository,
            ExpenseAccess expenseAccess) {

        this.expenseRepository = expenseRepository;
        this.employeeRepository = employeeRepository;
        this.expenseAccess = expenseAccess;
    }

    private Authentication currentAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private void requireManager() {
        if (!expenseAccess.isManager(currentAuthentication())) {
            throw new AccessDeniedException("Manager role required");
        }
    }

    private void requireSelf(Long employeeId) {
        if (!expenseAccess.isSelf(currentAuthentication(), employeeId)) {
            throw new AccessDeniedException(
                    "You can only modify your own expenses");
        }
    }

    private void requireSelfOrManager(Long employeeId) {
        if (!expenseAccess.isSelfOrManager(
                currentAuthentication(), employeeId)) {
            throw new AccessDeniedException(
                    "You cannot access another employee's expenses");
        }
    }

    private Expense findExpense(Long id) {

        return expenseRepository.findById(id)
                .orElseThrow(() -> {

                    logger.warn(
                            "Expense lookup failed: expenseId={}", id);

                    return new ExpenseNotFoundException(
                            "Expense not found with ID: " + id);
                });
    }

    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException("Employee not found with ID: " + id));
    }

    private void ensureSubmitted(Expense expense) {
        if (expense.getStatus() != ExpenseStatus.SUBMITTED) {
            throw new IllegalStateException(
                    "Only submitted expenses can be modified");
        }
    }

    private ExpenseResponseDTO mapToResponse(Expense expense) {
        return new ExpenseResponseDTO(
                expense.getId(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getDescription(),
                expense.getExpenseDate(),
                expense.getStatus(),
                expense.getEmployee().getId()
        );
    }

    public List<ExpenseResponseDTO> getAllExpenses() {
        requireManager();

        return expenseRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ExpenseResponseDTO getExpenseById(Long id) {
        Expense expense = findExpense(id);

        requireSelfOrManager(expense.getEmployee().getId());

        return mapToResponse(expense);
    }

    public List<ExpenseResponseDTO> getExpensesByEmployee(
            Long employeeId) {

        requireSelfOrManager(employeeId);
        findEmployee(employeeId);

        return expenseRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ExpenseResponseDTO createExpense(
            ExpenseRequestDTO request) {

        // Never trust employeeId from the request body.
        requireSelf(request.getEmployeeId());

        Employee employee = findEmployee(request.getEmployeeId());

        Expense expense = new Expense();
        expense.setEmployee(employee);
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setStatus(ExpenseStatus.SUBMITTED);

        Expense savedExpense = expenseRepository.save(expense);

        logger.info(
                "Expense saved: expenseId={}, employeeId={}",
                savedExpense.getId(),
                savedExpense.getEmployee().getId()
        );

        return mapToResponse(savedExpense);
    }

    public ExpenseResponseDTO updateExpense(
            Long id, ExpenseRequestDTO request) {

        Expense expense = findExpense(id);
        Long ownerId = expense.getEmployee().getId();

        requireSelf(ownerId);

        // Prevent changing ownership through the request body.
        if (!ownerId.equals(request.getEmployeeId())) {
            throw new AccessDeniedException(
                    "You cannot change the expense owner");
        }

        ensureSubmitted(expense);

        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());

        return mapToResponse(expenseRepository.save(expense));
    }

    public void deleteExpense(Long id) {
        Expense expense = findExpense(id);

        requireSelf(expense.getEmployee().getId());
        ensureSubmitted(expense);

        expenseRepository.delete(expense);
    }

    public ExpenseResponseDTO approveExpense(Long id) {
        requireManager();

        Expense expense = findExpense(id);

        if (expenseAccess.isSelf(
                currentAuthentication(),
                expense.getEmployee().getId())) {
            throw new AccessDeniedException(
                    "Managers cannot approve their own expenses");
        }

        ensureSubmitted(expense);

        expense.setStatus(ExpenseStatus.APPROVED);
        logger.info("Expense approval saved: expenseId={}", id);
        return mapToResponse(expenseRepository.save(expense));
    }

    public ExpenseResponseDTO rejectExpense(Long id) {
        requireManager();

        Expense expense = findExpense(id);

        if (expenseAccess.isSelf(
                currentAuthentication(),
                expense.getEmployee().getId())) {
            throw new AccessDeniedException(
                    "Managers cannot reject their own expenses");
        }

        ensureSubmitted(expense);

        expense.setStatus(ExpenseStatus.REJECTED);
        logger.info("Expense rejection saved: expenseId={}", id);
        return mapToResponse(expenseRepository.save(expense));

    }

    public Page<ExpenseResponseDTO> searchExpenses(
            ExpenseStatus status,
            String category,
            Long employeeId,
            int page,
            int size,
            String sortBy,
            String direction) {

        // Preserve Day 16 manager-only access.
        requireManager();
        logger.debug(
                "Searching expenses: status={}, employeeId={}, "
                        + "page={}, size={}, sortBy={}, direction={}",
                status, employeeId, page, size, sortBy, direction
        );
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        // Allow only known sortable properties.
        java.util.Set<String> allowedSortFields =
                java.util.Set.of(
                        "id", "amount", "expenseDate",
                        "category", "status");

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy);
        }

        Sort.Direction sortDirection;

        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Direction must be asc or desc");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(sortDirection, sortBy)
                        .and(Sort.by("id").ascending())
        );

        return expenseRepository.findAll(
                ExpenseSpecification.withFilters(
                        status, category, employeeId),
                pageable
        ).map(this::mapToResponse);
    }

}
