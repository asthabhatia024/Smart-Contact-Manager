console.log("this is script file")
const toggleSidebar=()=>{
	if($(".sidebar").is(":visible"))
		{
			$(".sidebar").css("display","none");
			$(".content").css("margin-left","0%");
			// band krna h 
		}else{
			//show krna h
			$(".sidebar").css("display","block");
		    $(".content").css("margin-left","20%");
		}
		
		//console.log("this is script file");

		//const toggleSidebar = () => {
		 //   $(".sidebar").toggleClass("show-sidebar");

//		    if ($(".sidebar").hasClass("show-sidebar")) {
		 //       $(".content").css("margin-left", "20%");
		//    } else {
		//        $(".content").css("margin-left", "0%");
	//	    }
	//	};

}
