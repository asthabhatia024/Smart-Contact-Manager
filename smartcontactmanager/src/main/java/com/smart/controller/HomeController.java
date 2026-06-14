package com.smart.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam; 

import com.smart.dao.UserRepository;
import com.smart.entities.User;
import com.smart.helper.Message;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.ResponseBody;
//
//import com.smart.dao.UserRepository;
//import com.smart.entities.User;

@Controller
public class HomeController {
	
	
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	@Autowired
	private UserRepository userRepository;

	@RequestMapping("/home")
	public String home(Model model) {
		model.addAttribute("title","Home-smart contact manager");
		return "home";
	}
	
	
	@RequestMapping("/about")
	public String about(Model model) {
		model.addAttribute("title","About-smart contact manager");
		return "about";
	}
	
	@RequestMapping("/signup")
	public String signup(Model model) {
		model.addAttribute("title","Register-smart contact manager");
		model.addAttribute("user",new User()); // blank field chli jyegi
		return "signup";
	}
	
	@RequestMapping("/signin")
	 public String CustomLogin(Model model) {
		 model.addAttribute("title", "Login Page");
		 return "login";
	 }
	
	
	//handler for registering user
	@RequestMapping(value="/do_register",method=RequestMethod.POST)
	public String registerUser( @Valid @ModelAttribute("user")User user,BindingResult  result1,@RequestParam(value="agreement",defaultValue="false")boolean agreement,Model model,HttpSession session)
	{
	
		try {
		if(!agreement) {
			System.out.println("YOU HAVE NOT AGRREED TO TERMS AND CONDITIONS");
			throw new Exception("YOU HAVE NOT AGRREED TO TERMS AND CONDITIONS");
		}
        if(result1.hasErrors()) {
		
			System.out.println("ERRORS" +result1.toString());
			model.addAttribute("user",user);
			return "signup";
		}
		
		
		user.setRole("ROLE_USER");
		user.setEnabled(true);
		user.setImageurl("default.png");
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		System.out.println("Agreement"+agreement);
		System.out.println("User"+user);
		
	  User result=this.userRepository.save(user);
		model.addAttribute("user",new User());
		session.setAttribute("message",new Message("Successfully Registered!!","alert-success"));
		return "signup";
		
	}
		catch(Exception e) {
			e.printStackTrace();
			model.addAttribute("user",user);
			session.setAttribute("message",new Message("something went wrong!!" + e.getMessage(),"alert-danger"));
			return "signup";
	}
		
}
}
