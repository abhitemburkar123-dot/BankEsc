package com.bankease.service;

import com.bankease.dao.AdminDAO;
import com.bankease.dao.BankAccountDAO;
import com.bankease.dao.TransactionDAO;
import com.bankease.dao.UserDAO;
import com.bankease.model.Admin;
import com.bankease.model.BankAccount;
import com.bankease.model.Transaction;
import com.bankease.model.User;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service class for admin operations
 */
public class AdminService {
    private final AdminDAO adminDAO;
    private final UserDAO userDAO;
    private final BankAccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public AdminService() {
        this.adminDAO = new AdminDAO();
        this.userDAO = new UserDAO();
        this.accountDAO = new BankAccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    /**
     * Authenticate admin login
     * @param username username
     * @param password password
     * @return Admin object if authentication successful
     * @throws SQLException if database operation fails
     */
    public Optional<Admin> loginAdmin(String username, String password) throws SQLException {
        Optional<Admin> adminOpt = adminDAO.findByUsername(username);
        
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            if (admin.getPassword().equals(password) && admin.isActive()) {
                // Update last login
                admin.updateLastLogin();
                adminDAO.updateLastLogin(admin.getAdminId(), admin.getLastLogin());
                return Optional.of(admin);
            }
        }
        
        return Optional.empty();
    }

    /**
     * Create a new admin
     * @param username username
     * @param password password
     * @param fullName full name
     * @param email email
     * @param role admin role (SUPER_ADMIN, ADMIN, SUPPORT)
     * @return Admin object
     * @throws SQLException if database operation fails
     */
    public Admin createAdmin(String username, String password, String fullName, String email, String role) 
            throws SQLException {
        
        // Check if username already exists
        if (adminDAO.usernameExists(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        
        // Check if email already exists
        if (adminDAO.emailExists(email)) {
            throw new IllegalArgumentException("Email already exists");
        }
        
        Admin admin = new Admin(username, password, fullName, email, role);
        return adminDAO.createAdmin(admin);
    }

    /**
     * Get all users
     * @return List of all users
     * @throws SQLException if database operation fails
     */
    public List<User> getAllUsers() throws SQLException {
        return userDAO.findAll();
    }

    /**
     * Get user by ID
     * @param userId user ID
     * @return Optional containing User if found
     * @throws SQLException if database operation fails
     */
    public Optional<User> getUserById(int userId) throws SQLException {
        return userDAO.findById(userId);
    }

    /**
     * Get user by username
     * @param username username
     * @return Optional containing User if found
     * @throws SQLException if database operation fails
     */
    public Optional<User> getUserByUsername(String username) throws SQLException {
        return userDAO.findByUsername(username);
    }

    /**
     * Update user status (active/inactive)
     * @param userId user ID
     * @param isActive active status
     * @return true if update successful
     * @throws SQLException if database operation fails
     */
    public boolean updateUserStatus(int userId, boolean isActive) throws SQLException {
        return userDAO.updateUserStatus(userId, isActive);
    }

    /**
     * Delete user
     * @param userId user ID
     * @return true if deletion successful
     * @throws SQLException if database operation fails
     */
    public boolean deleteUser(int userId) throws SQLException {
        return userDAO.deleteUser(userId);
    }

    /**
     * Get all accounts
     * @return List of all accounts
     * @throws SQLException if database operation fails
     */
    public List<BankAccount> getAllAccounts() throws SQLException {
        return accountDAO.findAll();
    }

    /**
     * Get accounts by user ID
     * @param userId user ID
     * @return List of accounts for the user
     * @throws SQLException if database operation fails
     */
    public List<BankAccount> getAccountsByUserId(int userId) throws SQLException {
        return accountDAO.findByUserId(userId);
    }

    /**
     * Get account by account number
     * @param accountNumber account number
     * @return Optional containing BankAccount if found
     * @throws SQLException if database operation fails
     */
    public Optional<BankAccount> getAccountByNumber(String accountNumber) throws SQLException {
        return accountDAO.findByAccountNumber(accountNumber);
    }

    /**
     * Freeze/unfreeze an account
     * @param accountNumber account number
     * @param isFrozen freeze status
     * @return true if update successful
     * @throws SQLException if database operation fails
     */
    public boolean updateAccountFrozenStatus(String accountNumber, boolean isFrozen) throws SQLException {
        Optional<BankAccount> accountOpt = accountDAO.findByAccountNumber(accountNumber);
        if (accountOpt.isEmpty()) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }
        
        return accountDAO.updateFrozenStatus(accountOpt.get().getAccountId(), isFrozen);
    }

    /**
     * Update account active status
     * @param accountNumber account number
     * @param isActive active status
     * @return true if update successful
     * @throws SQLException if database operation fails
     */
    public boolean updateAccountActiveStatus(String accountNumber, boolean isActive) throws SQLException {
        Optional<BankAccount> accountOpt = accountDAO.findByAccountNumber(accountNumber);
        if (accountOpt.isEmpty()) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }
        
        return accountDAO.updateActiveStatus(accountOpt.get().getAccountId(), isActive);
    }

    /**
     * Get all transactions
     * @return List of all transactions
     * @throws SQLException if database operation fails
     */
    public List<Transaction> getAllTransactions() throws SQLException {
        return transactionDAO.findAll();
    }

    /**
     * Get transactions by type
     * @param transactionType transaction type
     * @return List of transactions of the specified type
     * @throws SQLException if database operation fails
     */
    public List<Transaction> getTransactionsByType(String transactionType) throws SQLException {
        return transactionDAO.findByType(transactionType);
    }

    /**
     * Get transactions by status
     * @param status transaction status
     * @return List of transactions with the specified status
     * @throws SQLException if database operation fails
     */
    public List<Transaction> getTransactionsByStatus(String status) throws SQLException {
        return transactionDAO.findByStatus(status);
    }

    /**
     * Get transactions by date range
     * @param startDate start date
     * @param endDate end date
     * @return List of transactions in the date range
     * @throws SQLException if database operation fails
     */
    public List<Transaction> getTransactionsByDateRange(LocalDateTime startDate, LocalDateTime endDate) 
            throws SQLException {
        return transactionDAO.findByDateRange(startDate, endDate);
    }

    /**
     * Get transactions for a specific user
     * @param userId user ID
     * @return List of transactions for the user
     * @throws SQLException if database operation fails
     */
    public List<Transaction> getTransactionsByUserId(int userId) throws SQLException {
        return transactionDAO.findByUserId(userId);
    }

    /**
     * Get transactions for a specific account
     * @param accountNumber account number
     * @return List of transactions for the account
     * @throws SQLException if database operation fails
     */
    public List<Transaction> getTransactionsByAccount(String accountNumber) throws SQLException {
        Optional<BankAccount> accountOpt = accountDAO.findByAccountNumber(accountNumber);
        if (accountOpt.isEmpty()) {
            throw new IllegalArgumentException("Account not found: " + accountNumber);
        }
        
        return transactionDAO.findByAccountId(accountOpt.get().getAccountId());
    }

    /**
     * Update transaction status
     * @param transactionId transaction ID
     * @param status new status
     * @return true if update successful
     * @throws SQLException if database operation fails
     */
    public boolean updateTransactionStatus(int transactionId, String status) throws SQLException {
        return transactionDAO.updateStatus(transactionId, status);
    }

    /**
     * Get system statistics
     * @return array with [totalUsers, totalAccounts, totalTransactions, totalBalance]
     * @throws SQLException if database operation fails
     */
    public double[] getSystemStatistics() throws SQLException {
        List<User> users = userDAO.findAll();
        List<BankAccount> accounts = accountDAO.findAll();
        List<Transaction> transactions = transactionDAO.findAll();
        
        double totalBalance = accounts.stream()
                .filter(BankAccount::isActive)
                .mapToDouble(BankAccount::getBalance)
                .sum();
        
        return new double[]{
            users.size(),
            accounts.size(),
            transactions.size(),
            totalBalance
        };
    }

    /**
     * Get user statistics
     * @param userId user ID
     * @return array with [accountCount, totalBalance, transactionCount]
     * @throws SQLException if database operation fails
     */
    public double[] getUserStatistics(int userId) throws SQLException {
        List<BankAccount> accounts = accountDAO.findByUserId(userId);
        List<Transaction> transactions = transactionDAO.findByUserId(userId);
        
        double totalBalance = accounts.stream()
                .filter(BankAccount::isActive)
                .mapToDouble(BankAccount::getBalance)
                .sum();
        
        return new double[]{
            accounts.size(),
            totalBalance,
            transactions.size()
        };
    }

    /**
     * Search users by criteria
     * @param criteria search criteria (username, email, full name)
     * @param value search value
     * @return List of matching users
     * @throws SQLException if database operation fails
     */
    public List<User> searchUsers(String criteria, String value) throws SQLException {
        List<User> allUsers = userDAO.findAll();
        
        return allUsers.stream()
                .filter(user -> {
                    switch (criteria.toLowerCase()) {
                        case "username":
                            return user.getUsername().toLowerCase().contains(value.toLowerCase());
                        case "email":
                            return user.getEmail().toLowerCase().contains(value.toLowerCase());
                        case "fullname":
                            return user.getFullName().toLowerCase().contains(value.toLowerCase());
                        default:
                            return false;
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Search accounts by criteria
     * @param criteria search criteria (account_number, account_type, user_id)
     * @param value search value
     * @return List of matching accounts
     * @throws SQLException if database operation fails
     */
    public List<BankAccount> searchAccounts(String criteria, String value) throws SQLException {
        List<BankAccount> allAccounts = accountDAO.findAll();
        
        return allAccounts.stream()
                .filter(account -> {
                    switch (criteria.toLowerCase()) {
                        case "account_number":
                            return account.getAccountNumber().toLowerCase().contains(value.toLowerCase());
                        case "account_type":
                            return account.getAccountType().toLowerCase().contains(value.toLowerCase());
                        case "user_id":
                            return String.valueOf(account.getUserId()).equals(value);
                        default:
                            return false;
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Get all admins
     * @return List of all admins
     * @throws SQLException if database operation fails
     */
    public List<Admin> getAllAdmins() throws SQLException {
        return adminDAO.findAll();
    }

    /**
     * Get admins by role
     * @param role admin role
     * @return List of admins with the specified role
     * @throws SQLException if database operation fails
     */
    public List<Admin> getAdminsByRole(String role) throws SQLException {
        return adminDAO.findByRole(role);
    }

    /**
     * Update admin status
     * @param adminId admin ID
     * @param isActive active status
     * @return true if update successful
     * @throws SQLException if database operation fails
     */
    public boolean updateAdminStatus(int adminId, boolean isActive) throws SQLException {
        return adminDAO.updateActiveStatus(adminId, isActive);
    }

    /**
     * Delete admin
     * @param adminId admin ID
     * @return true if deletion successful
     * @throws SQLException if database operation fails
     */
    public boolean deleteAdmin(int adminId) throws SQLException {
        return adminDAO.deleteAdmin(adminId);
    }
} 