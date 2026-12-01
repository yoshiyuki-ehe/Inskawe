package com.tubes_pbw.demo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
class DemoApplicationTests {

	@Autowired
	private WebApplicationContext webApplicationContext;

	@Test
	void contextLoadsAndAllPagesRender() throws Exception {
		MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

		String[] urls = {
			"/",
			"/login",
			"/register",
			"/gallery",
			"/my-gallery",
			"/gallery/upload",
			"/gallery/edit/1",
			"/admin/users",
			"/admin/tags",
			"/admin/stats"
		};

		for (String url : urls) {
			mockMvc.perform(get(url)).andExpect(status().isOk());
		}
	}

}
