package com.multicampus.jblog.view.category.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.multicampus.jblog.biz.category.CategoryService;
import com.multicampus.jblog.biz.category.CategoryVO;

import jakarta.servlet.http.HttpSession;

@Controller
public class CategoryController {
	@Autowired
	private CategoryService categoryService;
	
	@RequestMapping("/addCategory.do")
	public String addCategory(CategoryVO vo, HttpSession session){
		vo.setBlogId((String)session.getAttribute("userId"));
		categoryService.addCategory(vo);
		return "getCategoryList.do";
	}
	
	@RequestMapping("/deleteCategory.do")
	public String deleteCategory(CategoryVO vo, HttpSession session){
		
		categoryService.deleteCategory(vo);
		return "getCategoryList.do";
	}
	
	@RequestMapping("/updateCategory.do")
	public String updateCategory(CategoryVO vo, HttpSession session){
		
		categoryService.updateCategory(vo);
		
		// 카테고리를 수정한 후, categoryFlag 정보를 삭제한다.
		session.removeAttribute("categoryFlag");
		
		return "getCategoryList.do";
	}
	
	@RequestMapping("/getCategory.do")
	public String getCategory(CategoryVO vo, HttpSession session, Model model){
		// 1. 상단에 출력할 카테고리 목록을 검색한다.
		vo.setBlogId((String)session.getAttribute("userId"));
		model.addAttribute("categoryList", categoryService.getCategoryList(vo));

		// 2. 세션에 categoryFlag를 update로 설정한다.
		session.setAttribute("categoryFlag", "update");
		
		// 3. 하단에 출력할 카테고리 상세 정보를 검색한다. 
		model.addAttribute("category", categoryService.getCategory(vo));
		return "blogadmin_category.jsp";
	}
		
	
	@RequestMapping("/getCategoryList.do")
	public String getCategoryList(CategoryVO vo, HttpSession session, Model model){
		vo.setBlogId((String)session.getAttribute("userId"));
		
		model.addAttribute("categoryList", categoryService.getCategoryList(vo));
		return "blogadmin_category.jsp";
	}

}
