package com.proje.maps.config;

import com.proje.maps.repo.*;
import com.proje.maps.resource.*;
import com.proje.maps.resource.Friendship.FriendshipStatus;
import com.proje.maps.service.NotificationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Configuration
public class DataSeeder {
    
    @Bean
    CommandLineRunner initDatabase(
            UserJpaRepository userRepository,
            FriendshipRepository friendshipRepository,
            DirectMessageRepository messageRepository,
            ActivityGroupRepository groupRepository,
            GroupBlogRepository blogRepository,
            NotificationService notificationService,
            PasswordEncoder passwordEncoder) {
        
        return args -> {
            // Check if Alya already exists (our demo user)
            Optional<User> existingAlya = userRepository.findByEmail("alya@travelshare.com");
            if (existingAlya.isPresent()) {
                System.out.println("✅ Demo data already exists. Skipping seeding.");
                return;
            }
            
            System.out.println("🌱 Seeding demo data...");
            
            // ==================== CREATE USERS ====================
            
            User alya = createUser(
                "Alya Demir",
                "alya@travelshare.com",
                "alya1234",
                passwordEncoder,
                "https://i.pravatar.cc/150?img=1",
                "Travel enthusiast 🌍 | Mountain lover ⛰️"
            );
            
            User mehmet = createUser(
                "Mehmet Yılmaz",
                "mehmet@travelshare.com",
                "mehmet1234",
                passwordEncoder,
                "https://i.pravatar.cc/150?img=12",
                "Adventure seeker | Photographer 📸"
            );
            
            User ayse = createUser(
                "Ayşe Kaya",
                "ayse@travelshare.com",
                "ayse1234",
                passwordEncoder,
                "https://i.pravatar.cc/150?img=5",
                "Beach lover 🏖️ | Digital nomad"
            );
            
            User can = createUser(
                "Can Öztürk",
                "can@travelshare.com",
                "can1234",
                passwordEncoder,
                "https://i.pravatar.cc/150?img=15",
                "Trekking enthusiast | Nature photographer"
            );
            
            User zeynep = createUser(
                "Zeynep Arslan",
                "zeynep@travelshare.com",
                "zeynep1234",
                passwordEncoder,
                "https://i.pravatar.cc/150?img=9",
                "Cultural explorer | Food blogger 🍜"
            );
            
            User emre = createUser(
                "Emre Çelik",
                "emre@travelshare.com",
                "emre1234",
                passwordEncoder,
                "https://i.pravatar.cc/150?img=13",
                "Road trip lover 🚗 | Travel vlogger"
            );
            
            // Save all users
            List<User> users = Arrays.asList(alya, mehmet, ayse, can, zeynep, emre);
            userRepository.saveAll(users);
            System.out.println("✅ Created " + users.size() + " users");
            
            // ==================== CREATE FRIENDSHIPS ====================
            
            // Alya's friends (ACCEPTED)
            createFriendship(alya, mehmet, FriendshipStatus.ACCEPTED, friendshipRepository);
            createFriendship(alya, ayse, FriendshipStatus.ACCEPTED, friendshipRepository);
            createFriendship(alya, can, FriendshipStatus.ACCEPTED, friendshipRepository);
            
            // Pending friend requests (Alya received)
            Friendship zeynepRequest = createFriendship(zeynep, alya, FriendshipStatus.PENDING, friendshipRepository);
            Friendship emreRequest = createFriendship(emre, alya, FriendshipStatus.PENDING, friendshipRepository);
            
            // Other friendships
            createFriendship(mehmet, ayse, FriendshipStatus.ACCEPTED, friendshipRepository);
            createFriendship(can, zeynep, FriendshipStatus.ACCEPTED, friendshipRepository);
            
            System.out.println("✅ Created friendships");
            
            // ==================== CREATE DIRECT MESSAGES ====================
            
            // Messages with Mehmet
            createMessage(mehmet, alya, "Hey Alya! How was your trip to Cappadocia?", true, messageRepository);
            createMessage(alya, mehmet, "It was amazing! The hot air balloon ride was unforgettable 🎈", true, messageRepository);
            createMessage(mehmet, alya, "Wow! I need to go there soon. Any recommendations?", true, messageRepository);
            createMessage(alya, mehmet, "Stay in Göreme, and book the balloon ride in advance!", true, messageRepository);
            
            // Messages with Ayşe (UNREAD)
            DirectMessage ayseMsg1 = createMessage(ayse, alya, "Alya! I'm planning a beach trip to Antalya next month", false, messageRepository);
            DirectMessage ayseMsg2 = createMessage(ayse, alya, "Would you like to join me? 🏖️", false, messageRepository);
            
            // Messages with Can
            createMessage(can, alya, "Hi! Are you joining the trekking group next weekend?", true, messageRepository);
            createMessage(alya, can, "Yes! I'm so excited for the Lycian Way trek 🥾", true, messageRepository);
            
            System.out.println("✅ Created messages");
            
            // ==================== CREATE ACTIVITY GROUPS ====================
            
            ActivityGroup trekkingGroup = createGroup(
                "Mountain Explorers",
                "Join us for exciting mountain trekking adventures",
                "🏔️",
                "#10b981",
                "TREKKING",
                50,
                false,
                alya,
                groupRepository
            );
            trekkingGroup.addMember(alya);
            trekkingGroup.addMember(mehmet);
            trekkingGroup.addMember(can);
            
            ActivityGroup beachGroup = createGroup(
                "Beach & Coastal",
                "Discover the most beautiful beaches and coastal destinations",
                "🏖️",
                "#06b6d4",
                "BEACH",
                100,
                false,
                ayse,
                groupRepository
            );
            beachGroup.addMember(ayse);
            beachGroup.addMember(alya);
            beachGroup.addMember(zeynep);
            
            ActivityGroup culturalGroup = createGroup(
                "Cultural Heritage Tours",
                "Explore historical sites and cultural heritage",
                "🏛️",
                "#8b5cf6",
                "CULTURAL_TOURS",
                75,
                false,
                zeynep,
                groupRepository
            );
            culturalGroup.addMember(zeynep);
            culturalGroup.addMember(mehmet);
            
            ActivityGroup roadTripGroup = createGroup(
                "Epic Road Trips",
                "Hit the road and explore scenic routes",
                "🚗",
                "#ef4444",
                "ROAD_TRIPS",
                60,
                false,
                emre,
                groupRepository
            );
            roadTripGroup.addMember(emre);
            roadTripGroup.addMember(can);
            roadTripGroup.addMember(alya);
            
            groupRepository.saveAll(Arrays.asList(trekkingGroup, beachGroup, culturalGroup, roadTripGroup));
            System.out.println("✅ Created activity groups");
            
            // ==================== CREATE GROUP BLOGS ====================
            
            GroupBlog blog1 = createBlog(
                trekkingGroup,
                mehmet,
                "Amazing Trek to Kaçkar Mountains",
                "We completed an incredible 5-day trek in Kaçkar Mountains. The views were breathtaking! The alpine lakes, lush green valleys, and challenging trails made it an unforgettable adventure. Highly recommend for experienced trekkers.",
                null,
                blogRepository
            );
            
            createBlog(
                trekkingGroup,
                can,
                "Lycian Way: Day 1-3 Summary",
                "Just finished the first three days of the Lycian Way. Started from Ölüdeniz and reached Faralya. The coastal views are stunning. Pro tip: Start early to avoid the midday heat!",
                null,
                blogRepository
            );
            
            createBlog(
                beachGroup,
                ayse,
                "Hidden Beaches of Kaş",
                "Discovered some amazing hidden beaches around Kaş. My favorites: Limanağzı Beach and Hidayet Bay. Crystal clear water and very peaceful. Perfect for a relaxing day!",
                null,
                blogRepository
            );
            
            createBlog(
                culturalGroup,
                zeynep,
                "Ephesus: A Journey Back in Time",
                "Visited the ancient city of Ephesus today. The Library of Celsus is even more impressive in person. Make sure to hire a guide to fully appreciate the history. Best visited early morning or late afternoon.",
                null,
                blogRepository
            );
            
            System.out.println("✅ Created group blogs");
            
            // ==================== CREATE NOTIFICATIONS ====================
            
            // Friend request notifications (for Alya)
            notificationService.createNotification(
                alya.getId(),
                "FRIEND_REQUEST",
                "New Friend Request",
                "Zeynep Arslan sent you a friend request",
                zeynepRequest.getId()
            );
            
            notificationService.createNotification(
                alya.getId(),
                "FRIEND_REQUEST",
                "New Friend Request",
                "Emre Çelik sent you a friend request",
                emreRequest.getId()
            );
            
            // Message notifications (UNREAD)
            notificationService.createNotification(
                alya.getId(),
                "MESSAGE",
                "New Message from Ayşe",
                "I'm planning a beach trip to Antalya next month",
                ayseMsg1.getId()
            );
            
            notificationService.createNotification(
                alya.getId(),
                "MESSAGE",
                "New Message from Ayşe",
                "Would you like to join me? 🏖️",
                ayseMsg2.getId()
            );
            
            // Group notifications
            notificationService.createNotification(
                alya.getId(),
                "GROUP_BLOG",
                "New Blog in Mountain Explorers",
                "Mehmet posted: Amazing Trek to Kaçkar Mountains",
                blog1.getId()
            );
            
            notificationService.createNotification(
                alya.getId(),
                "GROUP_MEMBER",
                "New Member in Epic Road Trips",
                "Can Öztürk joined the group",
                roadTripGroup.getId()
            );
            
            System.out.println("✅ Created notifications");
            
            // ==================== SUMMARY ====================
            
            System.out.println("\n╔═══════════════════════════════════════════════════════╗");
            System.out.println("║  🎉 DEMO DATA SEEDING COMPLETED SUCCESSFULLY! 🎉      ║");
            System.out.println("╚═══════════════════════════════════════════════════════╝");
            System.out.println("\n📧 LOGIN CREDENTIALS:");
            System.out.println("┌───────────────────────────────────────────────────────┐");
            System.out.println("│  👤 Alya:   alya@travelshare.com   │ Pass: alya123   │");
            System.out.println("│  👤 Mehmet: mehmet@travelshare.com │ Pass: mehmet123 │");
            System.out.println("│  👤 Ayşe:   ayse@travelshare.com   │ Pass: ayse123   │");
            System.out.println("│  👤 Can:    can@travelshare.com    │ Pass: can123    │");
            System.out.println("│  👤 Zeynep: zeynep@travelshare.com │ Pass: zeynep123 │");
            System.out.println("│  👤 Emre:   emre@travelshare.com   │ Pass: emre123   │");
            System.out.println("└───────────────────────────────────────────────────────┘");
            System.out.println("\n📊 DATA SUMMARY:");
            System.out.println("┌───────────────────────────────────────────────────────┐");
            System.out.println("│  👥 Users:         6 accounts created                 │");
            System.out.println("│  🤝 Friendships:   5 accepted, 2 pending              │");
            System.out.println("│  💬 Messages:      8 total (2 unread from Ayşe)       │");
            System.out.println("│  👥 Groups:        4 activity groups                  │");
            System.out.println("│  📝 Blogs:         4 group blog posts                 │");
            System.out.println("│  🔔 Notifications: 6 total (all unread)               │");
            System.out.println("└───────────────────────────────────────────────────────┘");
            System.out.println("\n💡 TIP: Login as Alya to see all features!");
            System.out.println("    - 2 pending friend requests to accept");
            System.out.println("    - 2 unread messages from Ayşe");
            System.out.println("    - Member of 4 activity groups");
            System.out.println("    - 6 notifications waiting\n");
        };
    }
    
    // ==================== HELPER METHODS ====================
    
    private User createUser(String name, String email, String password, 
                           PasswordEncoder encoder, String avatarUrl, String bio) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        user.setAvatarUrl(avatarUrl);
        user.setBio(bio);
        user.setIsActive(true);
        return user;
    }
    
    private Friendship createFriendship(User user, User friend, FriendshipStatus status, 
                                       FriendshipRepository repository) {
        Friendship friendship = new Friendship(user, friend);
        friendship.setStatus(status);
        if (status == FriendshipStatus.ACCEPTED) {
            friendship.setAcceptedAt(LocalDateTime.now().minusDays((long)(Math.random() * 30)));
        }
        return repository.save(friendship);
    }
    
    private DirectMessage createMessage(User sender, User receiver, String content, 
                                       boolean isRead, DirectMessageRepository repository) {
        DirectMessage message = new DirectMessage(sender, receiver, content);
        message.setIsRead(isRead);
        if (isRead) {
            message.setReadAt(LocalDateTime.now().minusHours((long)(Math.random() * 24)));
        }
        return repository.save(message);
    }
    
    private ActivityGroup createGroup(String name, String description, String icon, 
                                     String color, String category, Integer maxMembers,
                                     Boolean isPrivate, User creator,
                                     ActivityGroupRepository repository) {
        ActivityGroup group = new ActivityGroup();
        group.setName(name);
        group.setDescription(description);
        group.setIcon(icon);
        group.setColor(color);
        group.setCategory(category);
        group.setMaxMembers(maxMembers);
        group.setIsPrivate(isPrivate);
        group.setCreator(creator);
        return group;
    }
    
    private GroupBlog createBlog(ActivityGroup group, User author, String title, 
                                String content, String imageUrl, GroupBlogRepository repository) {
        GroupBlog blog = new GroupBlog(group, author, title, content);
        blog.setImageUrl(imageUrl);
        return repository.save(blog);
    }
}