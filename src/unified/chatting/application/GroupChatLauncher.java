package unified.chatting.application;

public class GroupChatLauncher {
    
    public static void main(String[] args) {
        // Define users and their screen positions
        String[] users = {"Tony", "Steve", "Thor"};
        int[] positions = {10, 400, 790};
        
        System.out.println("=== Launching Avengers Group Chat ===");
        
        for (int i = 0; i < users.length; i++) {
            final int index = i;
            new Thread(() -> {
                GroupChatUser user = new GroupChatUser(users[index], positions[index]);
                Thread t = new Thread(user);
                t.start();
            }).start();
            
            try {
                // Small delay to let windows open cleanly
                Thread.sleep(200);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}