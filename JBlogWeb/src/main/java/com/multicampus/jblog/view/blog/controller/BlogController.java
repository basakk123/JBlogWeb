package com.multicampus.jblog.view.blog.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.multicampus.jblog.biz.blog.BlogService;
import com.multicampus.jblog.biz.blog.BlogVO;
import com.multicampus.jblog.biz.category.CategoryService;
import com.multicampus.jblog.biz.category.CategoryVO;
import com.multicampus.jblog.biz.post.PostService;
import com.multicampus.jblog.biz.post.PostVO;

import jakarta.servlet.http.HttpSession;

@Controller
public class BlogController {
	@Autowired
	private BlogService blogService;
	@Autowired
	private CategoryService categoryService;
	@Autowired
	private PostService postService;
	
	@RequestMapping("/addBlog.do")
	public String addBlog(BlogVO vo, HttpSession session){
		vo.setBlogId((String)session.getAttribute("userId"));
		vo.setCntDisplayPost(10);
		vo.setStatus("운영");
		vo.setTag("NO Tags");
		vo.setFileName("j2eelogo.jpg");		
		blogService.addBlog(vo);
		
		CategoryVO categoryVO = new CategoryVO();
		categoryVO.setBlogId((String)session.getAttribute("userId"));
		categoryVO.setCategoryName("미분류");
		categoryVO.setCntDisplayPost(5);
		categoryVO.setDisplayType("타이틀");
		categoryVO.setDescription("모든 종류의 글을 등록할 수 있어요");
		categoryService.addCategory(categoryVO);
		
		session.setAttribute("blog", blogService.getBlog(vo));
		
		return "index.jsp";
	}
	
	@RequestMapping("/blogMain.do")
	public String blogMain(CategoryVO vo, HttpSession session, Model model){
		String blogId = null;
		if(vo.getBlogId() != null){
			blogId = vo.getBlogId();
			BlogVO blogVO = new BlogVO();
			blogVO.setBlogId(blogId);
			BlogVO blog = blogService.getBlog(blogVO);
			session.setAttribute("blog", blog);
		} else {
			blogId = (String)session.getAttribute("userId");
		}
		
		CategoryVO categoryVO = new CategoryVO();
		categoryVO.setBlogId(blogId);
		model.addAttribute("categoryList", categoryService.getCategoryList(categoryVO));
		
		PostVO postVO = new PostVO();
		postVO.setBlogId(blogId);
		if(vo.getCategoryId() == null)
			vo.setCategoryId("");
		postVO.setCategoryId("%" + vo.getCategoryId() + "%");
		model.addAttribute("postList", postService.getPostList(postVO));
		
		return "blogmain.jsp";
	}
	
	@RequestMapping("/deleteBlog.do")
	public String deleteBlog(BlogVO vo, HttpSession session){
		blogService.deleteBlog(vo);
		return "redirect:/getBlogList.do";
	}
	
	@RequestMapping("/getBlogList.do")
	public String getBlogList(BlogVO vo, HttpSession session, Model model){
		if(vo.getSearchCondition() == null)
			vo.setSearchCondition("TITLE");
		if(vo.getSearchKeyword() == null)
			vo.setSearchKeyword("");
		
		model.addAttribute("blogList", blogService.getBlogList(vo));
		return "index.jsp";
	}
	
	@RequestMapping("/requestBlogDelete.do")
	public String requestBlogDelete(BlogVO vo, HttpSession session){
		vo.setBlogId((String)session.getAttribute("userId"));
		blogService.requestBlogDelete(vo);
		return "index.jsp";
	}
	
	@RequestMapping("/updateBlog.do")
	public String updateBlog(BlogVO vo, HttpSession session){
		vo.setBlogId((String)session.getAttribute("userId"));
		blogService.updateBlog(vo);
		
		session.setAttribute("blog", vo);
		
		return "blogMain.do";
	}
}
