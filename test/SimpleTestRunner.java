// test/SimpleTestRunner.java - No external dependencies
package test;

import dao.*;
import models.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class SimpleTestRunner {
    
    private static int passedTests = 0;
    private static int failedTests = 0;
    private static int totalTests = 0;
    
    public static void main(String[] args) {
        System.out.println("=".repeat(80));
        System.out.println("WAVE APPLICATION - WHITE BOX TEST EXECUTION");
        System.out.println("=".repeat(80));
        
        // Run all test suites
        testBoardDAO();
        testCardDAO();
        testUserDAO();
        testWorkspaceDAO();
        
        // Print summary
        System.out.println("\n" + "=".repeat(80));
        System.out.println("TEST SUMMARY");
        System.out.println("=".repeat(80));
        System.out.println("Total Tests: " + totalTests);
        System.out.println("Passed: " + passedTests);
        System.out.println("Failed: " + failedTests);
        System.out.printf("Success Rate: %.2f%%\n", (passedTests * 100.0 / totalTests));
        System.out.println("=".repeat(80));
    }
    
    private static void testBoardDAO() {
        System.out.println("\n📁 Testing BoardDAO...");
        System.out.println("-".repeat(60));
        
        BoardDAO boardDAO = new BoardDAO();
        int workspaceId = getTestWorkspaceId();
        int userId = getTestUserId();
        
        // Test 1: Create Board (Statement Coverage)
        totalTests++;
        try {
            Board board = boardDAO.createBoard(workspaceId, "Test Board", "Test Description", userId, "private");
            if (board != null && board.getId() > 0) {
                System.out.println("✅ TC-BD-01: Create Board - PASSED");
                passedTests++;
                
                int boardId = board.getId();
                
                // Test 2: Edit Board (Branch Coverage)
                totalTests++;
                boolean edited = boardDAO.editBoard(boardId, userId, "Updated Board", "Updated Desc");
                if (edited) {
                    System.out.println("✅ TC-BD-02: Edit Board - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-BD-02: Edit Board - FAILED");
                    failedTests++;
                }
                
                // Test 3: Set Visibility (Path Coverage)
                totalTests++;
                boolean visibilitySet = boardDAO.setVisibility(boardId, userId, "public");
                if (visibilitySet) {
                    System.out.println("✅ TC-BD-03: Set Visibility - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-BD-03: Set Visibility - FAILED");
                    failedTests++;
                }
                
                // Test 4: isOwner (Condition Coverage)
                totalTests++;
                boolean isOwner = boardDAO.isOwner(boardId, userId);
                if (isOwner) {
                    System.out.println("✅ TC-BD-04: isOwner - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-BD-04: isOwner - FAILED");
                    failedTests++;
                }
                
                // Test 5: Archive Board (Branch Coverage)
                totalTests++;
                boolean archived = boardDAO.archiveBoard(boardId, userId);
                if (archived) {
                    System.out.println("✅ TC-BD-05: Archive Board - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-BD-05: Archive Board - FAILED");
                    failedTests++;
                }
                
                // Test 6: Delete Board (Path Coverage)
                totalTests++;
                boolean deleted = boardDAO.deleteBoard(boardId, userId);
                if (deleted) {
                    System.out.println("✅ TC-BD-06: Delete Board - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-BD-06: Delete Board - FAILED");
                    failedTests++;
                }
                
            } else {
                System.out.println("❌ TC-BD-01: Create Board - FAILED");
                failedTests++;
            }
        } catch (Exception e) {
            System.out.println("❌ BoardDAO tests failed: " + e.getMessage());
            failedTests++;
        }
    }
    
    private static void testCardDAO() {
        System.out.println("\n📁 Testing CardDAO...");
        System.out.println("-".repeat(60));
        
        CardDAO cardDAO = new CardDAO();
        ListDAO listDAO = new ListDAO();
        BoardDAO boardDAO = new BoardDAO();
        
        int workspaceId = getTestWorkspaceId();
        int userId = getTestUserId();
        
        try {
            // Create a board and list for testing
            Board board = boardDAO.createBoard(workspaceId, "Card Test Board", "Testing", userId, "private");
            if (board == null) {
                System.out.println("❌ Could not create test board");
                failedTests++;
                return;
            }
            
            TaskList list = listDAO.createList(board.getId(), "Test List");
            if (list == null) {
                System.out.println("❌ Could not create test list");
                failedTests++;
                return;
            }
            
            // Test 1: Create Card (Statement Coverage)
            totalTests++;
            Card card = cardDAO.createCard(list.getId(), "Test Card", "Test Description", userId);
            if (card != null && card.getId() > 0) {
                System.out.println("✅ TC-CD-01: Create Card - PASSED");
                passedTests++;
                
                int cardId = card.getId();
                
                // Test 2: Edit Card (Branch Coverage)
                totalTests++;
                boolean edited = cardDAO.editCard(cardId, "Updated Card", "Updated Description");
                if (edited) {
                    System.out.println("✅ TC-CD-02: Edit Card - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-CD-02: Edit Card - FAILED");
                    failedTests++;
                }
                
                // Test 3: Set Priority (Condition Coverage)
                totalTests++;
                boolean prioritySet = cardDAO.setPriority(cardId, "high");
                if (prioritySet) {
                    System.out.println("✅ TC-CD-03: Set Priority - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-CD-03: Set Priority - FAILED");
                    failedTests++;
                }
                
                // Test 4: Set Due Date (Branch Coverage)
                totalTests++;
                boolean dueDateSet = cardDAO.setDueDate(cardId, "2024-12-31");
                if (dueDateSet) {
                    System.out.println("✅ TC-CD-04: Set Due Date - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-CD-04: Set Due Date - FAILED");
                    failedTests++;
                }
                
                // Test 5: Add Checklist Item (Path Coverage)
                totalTests++;
                ChecklistItem item = cardDAO.addChecklistItem(cardId, "Task 1");
                if (item != null) {
                    System.out.println("✅ TC-CD-05: Add Checklist Item - PASSED");
                    passedTests++;
                    
                    // Test 6: Mark Checklist Complete
                    totalTests++;
                    boolean marked = cardDAO.setChecklistItemComplete(item.getId(), true);
                    if (marked) {
                        System.out.println("✅ TC-CD-06: Mark Checklist Complete - PASSED");
                        passedTests++;
                    } else {
                        System.out.println("❌ TC-CD-06: Mark Checklist Complete - FAILED");
                        failedTests++;
                    }
                } else {
                    System.out.println("❌ TC-CD-05: Add Checklist Item - FAILED");
                    failedTests++;
                }
                
                // Test 7: Add Comment (Branch Coverage)
                totalTests++;
                Comment comment = cardDAO.addComment(cardId, userId, "Test comment");
                if (comment != null) {
                    System.out.println("✅ TC-CD-07: Add Comment - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-CD-07: Add Comment - FAILED");
                    failedTests++;
                }
                
                // Test 8: Assign Member (Branch Coverage)
                totalTests++;
                boolean assigned = cardDAO.assignMember(cardId, userId);
                if (assigned) {
                    System.out.println("✅ TC-CD-08: Assign Member - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-CD-08: Assign Member - FAILED");
                    failedTests++;
                }
                
                // Test 9: Move Card (Path Coverage)
                totalTests++;
                boolean moved = cardDAO.moveCard(cardId, list.getId());
                if (moved) {
                    System.out.println("✅ TC-CD-09: Move Card - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-CD-09: Move Card - FAILED");
                    failedTests++;
                }
                
                // Test 10: Delete Card (Branch Coverage)
                totalTests++;
                boolean deleted = cardDAO.deleteCard(cardId);
                if (deleted) {
                    System.out.println("✅ TC-CD-10: Delete Card - PASSED");
                    passedTests++;
                } else {
                    System.out.println("❌ TC-CD-10: Delete Card - FAILED");
                    failedTests++;
                }
                
            } else {
                System.out.println("❌ TC-CD-01: Create Card - FAILED");
                failedTests++;
            }
            
            // Clean up
            boardDAO.deleteBoard(board.getId(), userId);
            
        } catch (Exception e) {
            System.out.println("❌ CardDAO tests failed: " + e.getMessage());
            failedTests++;
        }
    }
    
    private static void testUserDAO() {
        System.out.println("\n📁 Testing UserDAO...");
        System.out.println("-".repeat(60));
        
        UserDAO userDAO = new UserDAO();
        
        // Test 1: Create User (Statement Coverage)
        totalTests++;
        User newUser = new User("testuser_junit", "test_junit@test.com", "", "JUnit Test User");
        boolean created = userDAO.createUser(newUser, "testpass123");
        if (created) {
            System.out.println("✅ TC-UD-01: Create User - PASSED");
            passedTests++;
        } else {
            System.out.println("❌ TC-UD-01: Create User - FAILED");
            failedTests++;
        }
        
        // Test 2: Authenticate User (Path Coverage)
        totalTests++;
        User authenticated = userDAO.authenticateUser("testuser_junit", "testpass123");
        if (authenticated != null && authenticated.getUsername().equals("testuser_junit")) {
            System.out.println("✅ TC-UD-02: Authenticate User - PASSED");
            passedTests++;
        } else {
            System.out.println("❌ TC-UD-02: Authenticate User - FAILED");
            failedTests++;
        }
        
        // Test 3: Username Exists (Condition Coverage)
        totalTests++;
        boolean usernameExists = userDAO.isUsernameExists("testuser_junit");
        if (usernameExists) {
            System.out.println("✅ TC-UD-03: Username Exists - PASSED");
            passedTests++;
        } else {
            System.out.println("❌ TC-UD-03: Username Exists - FAILED");
            failedTests++;
        }
        
        // Test 4: Email Exists (Condition Coverage)
        totalTests++;
        boolean emailExists = userDAO.isEmailExists("test_junit@test.com");
        if (emailExists) {
            System.out.println("✅ TC-UD-04: Email Exists - PASSED");
            passedTests++;
        } else {
            System.out.println("❌ TC-UD-04: Email Exists - FAILED");
            failedTests++;
        }
        
        // Test 5: Update Profile (Path Coverage)
        if (authenticated != null) {
            totalTests++;
            boolean updated = userDAO.updateProfile(authenticated.getId(), "Updated Name", "updated@test.com");
            if (updated) {
                System.out.println("✅ TC-UD-05: Update Profile - PASSED");
                passedTests++;
            } else {
                System.out.println("❌ TC-UD-05: Update Profile - FAILED");
                failedTests++;
            }
        }
        
        // Clean up - delete test user
        try (Connection conn = models.DatabaseConnection.getConnection()) {
            String sql = "DELETE FROM users WHERE username = 'testuser_junit'";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.executeUpdate();
            }
        } catch (Exception e) {
            // Ignore cleanup errors
        }
    }
    
    private static void testWorkspaceDAO() {
        System.out.println("\n📁 Testing WorkspaceDAO...");
        System.out.println("-".repeat(60));
        
        WorkspaceDAO workspaceDAO = new WorkspaceDAO();
        int userId = getTestUserId();
        
        // Test 1: Create Workspace (Statement Coverage)
        totalTests++;
        Workspace ws = workspaceDAO.createWorkspace("Test Workspace", userId);
        if (ws != null && ws.getId() > 0) {
            System.out.println("✅ TC-WS-01: Create Workspace - PASSED");
            passedTests++;
            
            int workspaceId = ws.getId();
            
            // Test 2: Rename Workspace (Branch Coverage)
            totalTests++;
            boolean renamed = workspaceDAO.renameWorkspace(workspaceId, userId, "Renamed Workspace");
            if (renamed) {
                System.out.println("✅ TC-WS-02: Rename Workspace - PASSED");
                passedTests++;
            } else {
                System.out.println("❌ TC-WS-02: Rename Workspace - FAILED");
                failedTests++;
            }
            
            // Test 3: isOwner (Condition Coverage)
            totalTests++;
            boolean isOwner = workspaceDAO.isOwner(workspaceId, userId);
            if (isOwner) {
                System.out.println("✅ TC-WS-03: isOwner - PASSED");
                passedTests++;
            } else {
                System.out.println("❌ TC-WS-03: isOwner - FAILED");
                failedTests++;
            }
            
            // Test 4: isAdmin (Condition Coverage)
            totalTests++;
            boolean isAdmin = workspaceDAO.isAdmin(workspaceId, userId);
            if (isAdmin) {
                System.out.println("✅ TC-WS-04: isAdmin - PASSED");
                passedTests++;
            } else {
                System.out.println("❌ TC-WS-04: isAdmin - FAILED");
                failedTests++;
            }
            
            // Test 5: Delete Workspace (Path Coverage)
            totalTests++;
            boolean deleted = workspaceDAO.deleteWorkspace(workspaceId, userId);
            if (deleted) {
                System.out.println("✅ TC-WS-05: Delete Workspace - PASSED");
                passedTests++;
            } else {
                System.out.println("❌ TC-WS-05: Delete Workspace - FAILED");
                failedTests++;
            }
            
        } else {
            System.out.println("❌ TC-WS-01: Create Workspace - FAILED");
            failedTests++;
        }
    }
    
    // Helper methods
    private static int getTestWorkspaceId() {
        try (Connection conn = models.DatabaseConnection.getConnection()) {
            String sql = "SELECT id FROM workspaces LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1;
    }
    
    private static int getTestUserId() {
        try (Connection conn = models.DatabaseConnection.getConnection()) {
            String sql = "SELECT id FROM users LIMIT 1";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 1;
    }
}