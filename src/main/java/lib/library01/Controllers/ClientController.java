package lib.library01.Controllers;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import lib.library01.Models.Client;
import lib.library01.Repository.ClientRepository;

@Controller
public class ClientController {

    @Autowired
    private ClientRepository clientRepository;

    // show all clients
    @GetMapping("/client")
    public String client(Model model) {
        model.addAttribute("clients", clientRepository.findAll());
        return "client";
    }

    // edit client
    @GetMapping("/edit/{id}")
    public String editClient(@PathVariable("id") Long id, Model model) {
        model.addAttribute("client", clientRepository.findById(id).orElse(null));
        return "edit";
    }

    // update client
    @PostMapping("/update")
    public String updateClient(
            @RequestParam("id") Long id,
            @RequestParam("title") String title,
            @RequestParam("author") String author,
            @RequestParam("price") String price,
            @RequestParam("quantity") Long quantity,
            @RequestParam("image") MultipartFile image
    ) {
        Client client = clientRepository.findById(id).orElse(null);
        if (client != null) {
            client.setTitle(title);
            client.setAuthor(author);
            client.setPrice(price);
            client.setQuantity(quantity);

            // update image if new one uploaded
            if (!image.isEmpty()) {
                try {
                    Path makeDir = Paths.get("src/main/resources/static/images");
                    if (!Files.exists(makeDir)) {
                        Files.createDirectories(makeDir);
                    }
                    String originalFilename = image.getOriginalFilename();
                    String fileExtension = Optional.ofNullable(originalFilename)
                                                   .filter(f -> f.contains("."))
                                                   .map(f -> f.substring(f.lastIndexOf(".")))
                                                   .orElse(""); // Handle files without extension gracefully
                    String generatedFileName = UUID.randomUUID().toString() + fileExtension;
                    client.setImage(generatedFileName);
                    try (InputStream inputStream = image.getInputStream()) { // Use try-with-resources for InputStream
                        Files.copy(inputStream, makeDir.resolve(generatedFileName), StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (Exception e) {
                    // Log the error properly instead of just printing stack trace
                    System.err.println("Error uploading image: " + e.getMessage());
                    // Optionally, add error to model or redirect with error message
                }
            }

            clientRepository.save(client);
        }
        return "redirect:/client";
    }

    // delete client
    @GetMapping("/delete/{id}")
    public String deleteClient(@PathVariable("id") Long id) {
        clientRepository.deleteById(id);
        return "redirect:/client";
    }

    // handle create client
    @PostMapping("/client")
    public String postClient(
            @RequestParam("title") String title,
            @RequestParam("author") String author,
            @RequestParam("price") String price,
            @RequestParam("quantity") Long quantity,
            @RequestParam("image") MultipartFile image
    ) {
        Client client = new Client();
        client.setTitle(title);
        client.setAuthor(author);
        client.setPrice(price);
        client.setQuantity(quantity);

        // Handle file upload
        if (!image.isEmpty()) {
            try {
                Path makeDir = Paths.get("src/main/resources/static/images");
                if (!Files.exists(makeDir)) {
                    Files.createDirectories(makeDir);
                }
                String originalFilename = image.getOriginalFilename();
                String fileExtension = Optional.ofNullable(originalFilename)
                                               .filter(f -> f.contains("."))
                                               .map(f -> f.substring(f.lastIndexOf(".")))
                                               .orElse(""); // Handle files without extension gracefully
                String generatedFileName = UUID.randomUUID().toString() + fileExtension;
                client.setImage(generatedFileName);
                try (InputStream inputStream = image.getInputStream()) { // Use try-with-resources for InputStream
                    Files.copy(inputStream, makeDir.resolve(generatedFileName), StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (Exception e) {
                // Log the error properly instead of just printing stack trace
                System.err.println("Error uploading image: " + e.getMessage());
                // Optionally, add error to model or redirect with error message
            }
        }

        clientRepository.save(client);
        return "redirect:/client";
    }
}
