package com.explorelanka.backend.config;

import com.explorelanka.backend.dto.DestinationDTO;
import com.explorelanka.backend.dto.EventDTO;
import com.explorelanka.backend.dto.PackageDTO;
import com.explorelanka.backend.entity.Destination;
import com.explorelanka.backend.entity.Role;
import com.explorelanka.backend.entity.User;
import com.explorelanka.backend.repository.RoleRepository;
import com.explorelanka.backend.repository.UserRepository;
import com.explorelanka.backend.service.DestinationService;
import com.explorelanka.backend.service.EventService;
import com.explorelanka.backend.service.PackageService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    // Repositories
    private final RoleRepository roles;
    private final UserRepository users;

    // Password encryption
    private final PasswordEncoder encoder;

    // Services
    private final DestinationService destinations;
    private final PackageService packages;
    private final EventService events;

    // Read demo setting from application.properties
    @Value("${app.seed-demo:false}")
    private boolean demo;

    // Constructor
    public DataInitializer(
            RoleRepository roles,
            UserRepository users,
            PasswordEncoder encoder,
            DestinationService destinations,
            PackageService packages,
            EventService events) {

        this.roles = roles;
        this.users = users;
        this.encoder = encoder;
        this.destinations = destinations;
        this.packages = packages;
        this.events = events;
    }

    @Override
    @Transactional
    public void run(String... args) {

        // Create system roles
        String[] roleNames = {
                "TOURIST",
                "TOURISM_OPERATION_MANAGER",
                "BOOKING_MANAGER",
                "MARKETING_MANAGER",
                "TRANSPORT_MANAGER",
                "EVENT_MANAGER"
        };

        // Add roles only if they do not exist
        for (String roleName : roleNames) {

            if (roles.findByName(roleName).isEmpty()) {
                roles.save(new Role(roleName));
            }
        }

        // Stop if demo data is disabled
        if (!demo) {
            return;
        }

        // Create demo users only if user table is empty
        if (users.count() == 0) {

            String[] aliases = {
                    "tourist",
                    "tourism",
                    "booking",
                    "marketing",
                    "transport",
                    "event"
            };

            for (int i = 0; i < roleNames.length; i++) {

                User user = new User();

                // Set user name
                if (i == 0) {
                    user.setName("Alex Morgan");
                } else {
                    user.setName(aliases[i] + " manager");
                }

                // Set email
                user.setEmail(
                        aliases[i] + "@explorelanka.demo"
                );

                // Encrypt and save password
                user.setPassword(
                        encoder.encode("Explore123!")
                );

                // Get role
                Role role = roles.findByName(roleNames[i])
                        .orElseThrow();

                // Add role to user
                user.setRoles(
                        new HashSet<>(Set.of(role))
                );

                // Save user
                users.save(user);
            }
        }

        // Create destinations only if none exist
        if (destinations.findAll().isEmpty()) {

            // Destination names
            String[] titles = {
                    "Sigiriya",
                    "Ella",
                    "Mirissa",
                    "Kandy",
                    "Yala",
                    "Galle"
            };

            // Destination locations
            String[] locations = {
                    "Central Province",
                    "Uva Province",
                    "Southern Coast",
                    "Central Province",
                    "Southern Province",
                    "Southern Coast"
            };

            // Destination categories
            String[] categories = {
                    "Heritage",
                    "Nature",
                    "Beach",
                    "Culture",
                    "Wildlife",
                    "Heritage"
            };

            // Image IDs
            String[] photos = {
                    "photo-1588598198321-9735fd52455b",
                    "photo-1566766189268-ecac9118f2b7",
                    "photo-1510414842594-a61c69b5ae57",
                    "photo-1642095012245-bda8033e8ee3",
                    "photo-1549366021-9f761d450615",
                    "photo-1579989197111-928f586796a3"
            };

            // Destination descriptions
            String[] descriptions = {
                    "Climb the ancient Lion Rock and discover royal gardens, timeless frescoes, and panoramic island views.",

                    "Slow down among tea-covered hills, misty trails, and the iconic Nine Arch Bridge.",

                    "Find your own stretch of golden sand, ocean sunsets, and laid-back coastal life.",

                    "Explore the island's cultural heart, sacred temples, and peaceful lakeside walks.",

                    "Journey into the wild with a guided safari through Sri Lanka's remarkable national park.",

                    "Wander cobbled lanes, ocean-facing ramparts, and the storied streets of Galle Fort."
            };

            // Package names
            String[] packageNames = {
                    "The Cultural Triangle",
                    "Into the Hill Country",
                    "Southern Coast Escape",
                    "Kandy Cultural Journey",
                    "Wild at Heart Safari",
                    "Galle & the South"
            };

            // Package durations
            int[] durations = {
                    5,
                    4,
                    3,
                    3,
                    2,
                    4
            };

            // Package prices
            int[] prices = {
                    48500,
                    36500,
                    28000,
                    32000,
                    24500,
                    39000
            };

            // Create destinations and packages
            for (int i = 0; i < titles.length; i++) {

                // Build image URL
                String image =
                        "https://images.unsplash.com/"
                                + photos[i]
                                + "?auto=format&fit=crop&w=1200&q=85";

                // Create destination
                Destination destination =
                        destinations.create(
                                new DestinationDTO(
                                        titles[i],
                                        locations[i],
                                        descriptions[i],
                                        image,
                                        categories[i],
                                        true
                                )
                        );

                // Create package for destination
                packages.create(
                        new PackageDTO(
                                packageNames[i],
                                destination.getDestinationId(),
                                durations[i],
                                BigDecimal.valueOf(prices[i]),
                                descriptions[i],
                                image,
                                true
                        )
                );
            }
        }

        // Create demo event only if no events exist
        if (events.findAll().isEmpty()) {

            events.create(
                    new EventDTO(
                            "Kandy Cultural Evening",
                            "An evening of traditional dance, local food, and island stories.",
                            "Kandy",
                            LocalDate.now().plusDays(20),
                            "https://images.unsplash.com/photo-1566766188646-5d0310191714?auto=format&fit=crop&w=1000&q=80",
                            true
                    )
            );
        }
    }
}