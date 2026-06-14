//package com.smart.controller;
//
//import java.io.File;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.nio.file.StandardCopyOption;
//import java.security.Principal;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.io.ClassPathResource;
//import org.springframework.stereotype.Controller;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.ModelAttribute;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.multipart.MultipartFile;
//
//import com.smart.dao.UserRepository;
//import com.smart.entities.Contact;
//import com.smart.entities.User;
//import com.smart.helper.Message;
//
//import jakarta.servlet.http.HttpSession;
//
//import org.springframework.ui.Model;
//
//
//
//
//@Controller
//@RequestMapping("/user")
//public class UserController {
//	
//	@Autowired
//	private UserRepository userRepository;
//	//method for adding common data for response
//	@ModelAttribute
//	public void addCommonData(Model model ,Principal principal) {
//		String userName=principal.getName();
//		System.out.println("USERNAME"+userName);
//		User user=userRepository.getUserByUserName(userName);
//		System.out.println("USER"+user);
//		model.addAttribute("user",user);
//	}
//	// dashboard home
//	
//	@RequestMapping("/index")
//	public String dashboard(Model model,Principal principal) 
//	{
//		model.addAttribute("title","User Dashboard");
//		return "normal/user_dashboard";
//	}
//
////	private UserRepository getUserByUserName(String userName) {
////		// TODO Auto-generated method stub
////		return null;
////	}
//	//open add form for handler
//	@GetMapping("/add-contact")
//	public String openAddContactForm(Model model) {
//		model.addAttribute("title","Add Contact");
//		model.addAttribute("contact",new Contact());
//		return "normal/Add_contact_form";
//	}
//	
//	@PostMapping("/process-contact")
//	public String processcontact(
//			@ModelAttribute Contact contact,
//			@RequestParam("profileImage")
//			MultipartFile file,
//			Principal principal,
//			HttpSession session) 
//	{
//	
//	try {
//	    String username = principal.getName();
//
//	    // 2️⃣ fetch user from DB
//	    User user = this.userRepository.getUserByUserName(username);
//	    
//	    
//	    //processing and uploading file
//	    if(file.isEmpty()) {
//	    	System.out.println("file is empty");
//	    	//if the file is empty then try our message
//	    }
//	    else {
//	    	//upload the file to folder and update the  name to contact
//	    	contact.setImage(file.getOriginalFilename());
//	     File saveFile =	new ClassPathResource("static/img").getFile();
//	     
//	     Path path = Paths.get(saveFile.getAbsolutePath()+File.separator+file.getOriginalFilename());
//	     Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
//	     System.out.println("Image is uploaded");
//	    }
//	    
//	    
//
//	    // 3️⃣ set relationship (VERY IMPORTANT)
//	    contact.setUser(user);
//	    user.getContacts().add(contact);
//	    
//	    
//
//	    // 4️⃣ save
//	    this.userRepository.save(user);//this line is saving the data n database
//	    
//	    
//
//	    System.out.println("DATA " + contact);
//	    System.out.println("Added to database");
//	    session.setAttribute("message",new Message("Your contact is added!! add more","success"));
//	}
//	catch(Exception e) {
//		System.out.println("Errors"+e.getMessage());
//		e.printStackTrace();
//		 session.setAttribute("message",new Message("Something went wrong!! Try again","danger"));
//	}
//
//	    return "normal/Add_contact_form";
//	}
//
//}     

package com.smart.controller;

import java.io.File;
import org.springframework.data.domain.Pageable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model; // 🔄 MODIFIED (moved properly with imports)
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.PathVariable;

import com.smart.dao.ContactRepository;
import com.smart.dao.UserRepository;
import com.smart.entities.Contact;
import com.smart.entities.User;
import com.smart.helper.Message;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ContactRepository contactRepository;

    // ✅ ADDED: Principal + HttpSession + message handling
    @ModelAttribute
    public void addCommonData(Model model, Principal principal, HttpSession session) {

        if (principal != null) {  // ✅ ADDED (null safety)
            String userName = principal.getName();
            User user = userRepository.getUserByUserName(userName);
            model.addAttribute("user", user);
        }

        // ✅ ADDED: Message handling moved here (CORRECT PLACE)
        Message message = (Message) session.getAttribute("message");
        if (message != null) {
            model.addAttribute("message", message);
            session.removeAttribute("message");
        }
    }

    // Dashboard
    @RequestMapping("/index")
    public String dashboard(Model model) {
        model.addAttribute("title", "User Dashboard");
        return "normal/user_dashboard";
    }

    // Open Add Contact Form
    @GetMapping("/add-contact")
    public String openAddContactForm(Model model) {
        model.addAttribute("title", "Add Contact");
        model.addAttribute("contact", new Contact());
        return "normal/Add_contact_form";
    }

 
    @PostMapping("/process-contact")
    public String processContact(
            @ModelAttribute Contact contact,
            @RequestParam("profileImage") MultipartFile file,
            Principal principal,
            HttpSession session) {

        try {

            //Removed duplicate user fetching
            String username = principal.getName();
            User user = userRepository.getUserByUserName(username);

            if (!file.isEmpty()) {

                // save image name in DB
                contact.setImage(file.getOriginalFilename());

                // get static/img folder
                File saveFile = new ClassPathResource("static/img").getFile();

                // full path
                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + file.getOriginalFilename());

                // copy file
                Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

                System.out.println("Image uploaded successfully");

            } else {

                contact.setImage("contact.png");
            }

            //Proper relationship setup
            contact.setUser(user);
            user.getContacts().add(contact);

            userRepository.save(user);

            //Session message only set here
            session.setAttribute("message",
                    new Message("Your contact is added successfully!", "success"));

        } catch (Exception e) {

            e.printStackTrace();

            session.setAttribute("message",
                    new Message("Something went wrong! Try again.", "danger"));
        }

        //Redirect to prevent duplicate submission
        return "redirect:/user/add-contact";
    }
    //show contact handler 
    //per page =5 contacts 5n
    //current page=0[page]
    @GetMapping("/show-contacts/{page}")
    public String showContacts(@PathVariable("page")  Integer page,Model m,Principal principal){
    	m.addAttribute("title","show User Contacts");
    String userName=	principal.getName();
    User user=this.userRepository.getUserByUserName(userName);
//    List<Contact>contact=user.getContacts();
    Pageable pageable=PageRequest.of(page, 3);    	
    	Page<Contact> contacts = this.contactRepository.findContactsByUser(user.getId(),pageable);
    	m.addAttribute("contacts", contacts);
    	m.addAttribute("currentpage", page);
    	m.addAttribute("totalpages", contacts.getTotalPages());
    	return "normal/show_contact";
    }
  // @GetMapping("/user/contact/{cid}")
  //  public String showContactDetail(@PathVariable("cId")Integer cId)
   // {
   // 	System.out.println("CID"+ cId);
   // 	return "normal/contact_detail";
    	
//    @GetMapping("/contact/{cid}")
//    public String showContactDetail(@PathVariable("cid") Integer cid, Model model,Principal principal) {
//
//        Contact contact = this.contactRepository.findById(cid).get();
//        String userName=principal.getName();
//       User user= this.userRepository.getUserByUserName(userName);
//       if(user.getId()==contact.getUser().getId()) {
//            model.addAttribute("contact", contact);
//            model.addAttribute("title",contact.getName());
//       }
//
//        return "normal/contact_detail";
//    }
    
    @GetMapping("/contact/{cid}")
    public String showContactDetail(@PathVariable("cid") Integer cid, Model model, Principal principal) {

        Contact contact = this.contactRepository.findById(cid).get();
        String userName = principal.getName();
        User user = this.userRepository.getUserByUserName(userName);

        if(user.getId() == contact.getUser().getId()) {
            model.addAttribute("contact", contact);
            model.addAttribute("title", contact.getName());
        }

        return "normal/contact_detail";
    }
    @GetMapping("/delete/{cid}")
    public String deleteContact(@PathVariable("cid") Integer cid,
                                Principal principal,
                                HttpSession session) {

        Optional<Contact> contactOptional = this.contactRepository.findById(cid);

        if (contactOptional.isPresent()) {

            Contact contact = contactOptional.get();

            String userName = principal.getName();
            User user = this.userRepository.getUserByUserName(userName);

            // only owner can delete
            if (user.getId() == contact.getUser().getId()) {

                this.contactRepository.delete(contact);

                session.setAttribute("message",
                        new Message("Contact deleted successfully!", "success"));

            } else {

                session.setAttribute("message",
                        new Message("You are not allowed to delete this contact!", "danger"));
            }
        }

        return "redirect:/user/show-contacts/0";
    }
    
    //open update form handler
    @PostMapping("/update-contact/{cid}")
   public String updateForm(@PathVariable("cid") Integer cid,Model m) {
    	m.addAttribute("title","update contact");
    	 Contact contact= this.contactRepository.findById(cid).get();
    	 m.addAttribute("contact",contact);
    	return "normal/update_Form";
    	
    	
    }
    //update contact handler
    @RequestMapping(value="/process-update",method=RequestMethod.POST)
    public String updateHandler(@ModelAttribute Contact contact,@RequestParam("profileImage") MultipartFile file,Model m,HttpSession session) {
    	try {
    		//image
    		if(!file.isEmpty()) {
    			//file work
    			//new file update
    			
    		}
    		
    	} catch(Exception e){
    		e.printStackTrace();
    		
    	}
    	System.out.println("CONTACT NAME"+contact.getName());
    System.out.println("CONTACT ID"+contact.getcId());
    	
    	return"";
    	
    }
}