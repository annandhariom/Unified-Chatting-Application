package unified.chatting.application;

public class PersonalChatLauncher {
    
    public static void main(String[] args) {
        // Define users
        String[] allUsers = {"Anand", "Yatharth", "Aditya"};
        // Positions coordinates (Tight spacing like the group chat)
        int[] positions = {10, 400, 790};
        
        System.out.println("=== Starting Personal Chat Application ===");
        
        for (int i = 0; i < allUsers.length; i++) {
            final int index = i;
            new Thread(() -> {
                // Pass the specific user, the list of all users, and position
                PersonalChatUser user = new PersonalChatUser(allUsers[index], allUsers, positions[index]);
                Thread t = new Thread(user);
                t.start();
            }).start();
            
            // Small delay to ensure clean connection sequence
            try { Thread.sleep(200); } catch (Exception e) { e.printStackTrace(); }
        }
    }
}