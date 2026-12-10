package com.example.bookshop.config;
import com.example.bookshop.entity.Author;
import com.example.bookshop.entity.Category;
import com.example.bookshop.entity.Publisher;
import com.example.bookshop.entity.Role;
import com.example.bookshop.entity.User;
import com.example.bookshop.repository.AuthorRepository;
import com.example.bookshop.repository.CategoryRepository;
import com.example.bookshop.repository.PublisherRepository;
import com.example.bookshop.repository.RoleRepository;
import com.example.bookshop.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CategoryRepository categoryRepository;
    private final PublisherRepository publisherRepository;
    private final AuthorRepository authorRepository;

    @Override
    public void run(String... args) throws Exception {
        initRolesAndAdmin();
        
        initCategories();
        initPublishers();
        initAuthors();
    }

    private void initRolesAndAdmin() {
        if (roleRepository.count() == 0) {
            Role roleUser = new Role();
            roleUser.setRoleName("ROLE_USER"); 

            Role roleAdmin = new Role();
            roleAdmin.setRoleName("ROLE_ADMIN");

            roleRepository.saveAll(List.of(roleUser, roleAdmin));
            System.out.println("Đã khởi tạo thành công dữ liệu cho bảng Role!");
        }

        String adminEmail = "admin@gmail.com"; 
        if (!userRepository.existsByEmail(adminEmail)) {
            try {
                Role role = roleRepository.findByRoleName("ROLE_ADMIN")
                        .orElseThrow(() -> new RuntimeException("Lỗi: Không tìm thấy ROLE_ADMIN."));

                User admin = new User();
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode("admin123")); 
                admin.setFullName("Quản trị viên");
                admin.setActive(true); 
                admin.setRoles(Set.of(role)); 

                userRepository.save(admin);
                System.out.println("=========================================================");
                System.out.println("-> TẠO ADMIN THÀNH CÔNG!");
                System.out.println("-> Email: " + adminEmail);
                System.out.println("=========================================================");
            } catch (Exception e) {
                System.err.println("-> LỖI KHI TẠO ADMIN:");
                e.printStackTrace();
            }
        } else {
            System.out.println("-> Tài khoản Admin (" + adminEmail + ") đã tồn tại trong database.");
        }
    }

    private void initCategories() {
        getOrCreateCategory("Văn học Trong Nước", "Các tác phẩm văn học của tác giả Việt Nam");
        getOrCreateCategory("Văn học Nước Ngoài", "Các tác phẩm văn học kinh điển thế giới");
        getOrCreateCategory("Khoa học - Viễn tưởng", "Sách khám phá khoa học và viễn tưởng");
        getOrCreateCategory("Kinh tế - Kỹ năng", "Sách kinh doanh kỹ năng sống và phát triển bản thân");
        getOrCreateCategory("Công nghệ Thông tin", "Sách lập trình công nghệ và kỹ thuật phần mềm");
        System.out.println("Đã khởi tạo dữ liệu Category!");
    }

    private void initPublishers() {
        getOrCreatePublisher("NXB Trẻ");
        getOrCreatePublisher("NXB Kim Đồng");
        getOrCreatePublisher("NXB Nhã Nam");
        getOrCreatePublisher("NXB Văn Học");
        getOrCreatePublisher("NXB Thế Giới");
        getOrCreatePublisher("NXB Dân Trí");
        getOrCreatePublisher("NXB Bách Khoa");
        System.out.println("Đã khởi tạo dữ liệu Publisher!");
    }

    private void initAuthors() {
        getOrCreateAuthor("Nguyễn Nhật Ánh");
        getOrCreateAuthor("J.K. Rowling");
        getOrCreateAuthor("Tô Hoài");
        getOrCreateAuthor("Vũ Trọng Phụng");
        getOrCreateAuthor("Nam Cao");
        getOrCreateAuthor("Nguyễn Ngọc Tư");
        getOrCreateAuthor("Paulo Coelho");
        getOrCreateAuthor("Antoine de Saint-Exupéry");
        getOrCreateAuthor("Haruki Murakami");
        getOrCreateAuthor("Stephen Hawking");
        getOrCreateAuthor("Carl Sagan");
        getOrCreateAuthor("Lưu Từ Hân");
        getOrCreateAuthor("Dale Carnegie");
        getOrCreateAuthor("James Clear");
        getOrCreateAuthor("Robert Kiyosaki");
        getOrCreateAuthor("Robert C. Martin");
        getOrCreateAuthor("Craig Walls");
        System.out.println("Đã khởi tạo dữ liệu Author!");
    }

    private Category getOrCreateCategory(String name, String description) {
        return categoryRepository.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> {
                    Category cat = new Category();
                    cat.setName(name);
                    cat.setDescription(description);
                    return categoryRepository.save(cat);
                });
    }

    private Publisher getOrCreatePublisher(String name) {
        return publisherRepository.findAll().stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> {
                    Publisher pub = new Publisher();
                    pub.setName(name);
                    return publisherRepository.save(pub);
                });
    }

    private Author getOrCreateAuthor(String name) {
        return authorRepository.findAll().stream()
                .filter(a -> a.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElseGet(() -> {
                    Author auth = new Author();
                    auth.setName(name);
                    return authorRepository.save(auth);
                });
    }
}
