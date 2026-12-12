package com.shoppass.config;

import com.shoppass.model.*;
import com.shoppass.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(UserAccountRepository users,
                           BayRepository bays,
                           ToolRepository tools,
                           CertificationRepository certifications,
                           BookingRepository bookings,
                           PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) {
                return;
            }

            UserAccount admin = user("Alex Admin", "admin@shoppass.local", "password123", Role.ADMINISTRATOR, encoder);
            UserAccount supervisor = user("Sam Supervisor", "supervisor@shoppass.local", "password123", Role.SUPERVISOR, encoder);
            UserAccount maya = user("Maya Chen", "maya@shoppass.local", "password123", Role.MEMBER, encoder);
            UserAccount jordan = user("Jordan Lee", "jordan@shoppass.local", "password123", Role.MEMBER, encoder);
            UserAccount riley = user("Riley Park", "riley@shoppass.local", "password123", Role.MEMBER, encoder);
            users.save(admin);
            users.save(supervisor);
            users.save(maya);
            users.save(jordan);
            users.save(riley);

            Bay booth2 = bay("Booth 2", "Welding Wing A");
            Bay woodBay = bay("Wood Bay 1", "Carpentry Hall");
            Bay openBay = bay("Open Bench", "General Floor");
            bays.save(booth2);
            bays.save(woodBay);
            bays.save(openBay);

            Tool mig = tool("MIG Welder", "Hot Work", booth2);
            Tool plasma = tool("Plasma Cutter", "Hot Work", booth2);
            Tool tablesaw = tool("Table Saw", "Wood Shop Safety", woodBay);
            Tool mitre = tool("Mitre Saw", "Wood Shop Safety", woodBay);
            tools.save(mig);
            tools.save(plasma);
            tools.save(tablesaw);
            tools.save(mitre);
            // Open Bench has no tools on purpose

            Certification mayaHot = cert(maya, "Hot Work", LocalDate.now().plusMonths(6), supervisor);
            Certification jordanWood = cert(jordan, "Wood Shop Safety", LocalDate.now().plusDays(10), supervisor);
            Certification jordanHotExpired = cert(jordan, "Hot Work", LocalDate.now().minusDays(5), supervisor);
            certifications.save(mayaHot);
            certifications.save(jordanWood);
            certifications.save(jordanHotExpired);

            LocalDateTime tomorrow = LocalDate.now().plusDays(1).atTime(LocalTime.of(14, 0));
            Booking booking = new Booking();
            booking.setMember(maya);
            booking.setBay(booth2);
            booking.setStartAt(tomorrow);
            booking.setEndAt(tomorrow.plusHours(2));
            booking.setStatus(BookingStatus.CONFIRMED);
            bookings.save(booking);
        };
    }

    private static UserAccount user(String name, String email, String password, Role role, PasswordEncoder encoder) {
        UserAccount u = new UserAccount();
        u.setName(name);
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(password));
        u.setRole(role);
        return u;
    }

    private static Bay bay(String name, String location) {
        Bay b = new Bay();
        b.setName(name);
        b.setLocation(location);
        return b;
    }

    private static Tool tool(String name, String cert, Bay bay) {
        Tool t = new Tool();
        t.setName(name);
        t.setRequiredCertificationType(cert);
        t.setBay(bay);
        bay.getTools().add(t);
        return t;
    }

    private static Certification cert(UserAccount member, String type, LocalDate expires, UserAccount by) {
        Certification c = new Certification();
        c.setMember(member);
        c.setCertificationType(type);
        c.setGrantedOn(LocalDate.now().minusMonths(1));
        c.setExpiresOn(expires);
        c.setGrantedBy(by);
        return c;
    }
}
