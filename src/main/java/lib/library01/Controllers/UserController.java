package lib.library01.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import lib.library01.Models.User;
import lib.library01.Repository.UserRepository;

@Controller
@RequestMapping("/")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // home page
    @GetMapping({"", "/"})
    public String index(Model model) {
        model.addAttribute("home", new User());
        userRepository.findAll();
        return "index";
    }
    // dashboard page
    @GetMapping("/dash")
    public String dashboard(Model model) {
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("dashboard", new User());
        return "dash";
    }

    // login page
    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("login", new User());
        return "login";
    }

    // register page
    @GetMapping("/register")
    public String register() {
        return "register";
    }

    // handle register form
    @PostMapping("/register")
    public String postRegister(
            @RequestParam("username") String username,
            @RequestParam("email") String email,
            @RequestParam("password") String password
    ) {
        User new_User = new User();
        new_User.setUsername(username);
        new_User.setEmail(email);
        new_User.setPassword(passwordEncoder.encode(password));
        new_User.setRole("USER");

        userRepository.save(new_User);
        return "redirect:/login";
    }
}
