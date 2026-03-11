package com.example.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.example.config.SecurityConfig;
import com.example.service.EmployeeService;

@WebMvcTest(EmployeeController.class)
@Import(SecurityConfig.class)
public class EmployeeControllerSecurityTest {

  @Autowired private MockMvc mockMvc;

  @MockBean private EmployeeService employeeService;

  @Test
  public void testRenderContentExample_withXssPayload_shouldEscapeHtml() throws Exception {
    String xssPayload = "<script>alert('XSS')</script>";

    MvcResult result =
        mockMvc
            .perform(
                get("/api/render-content")
                    .param("userInput", xssPayload)
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andReturn();

    String content = result.getResponse().getContentAsString();
    assertThat(content).doesNotContain("<script>");
    assertThat(content).doesNotContain("alert('XSS')");
    assertThat(content).contains("&lt;script&gt;");
    assertThat(content).contains("&lt;/script&gt;");
  }

  @Test
  public void testRenderContentExample_withHtmlTags_shouldEscapeHtml() throws Exception {
    String htmlPayload = "<img src=x onerror=alert('XSS')>";

    MvcResult result =
        mockMvc
            .perform(
                get("/api/render-content")
                    .param("userInput", htmlPayload)
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andReturn();

    String content = result.getResponse().getContentAsString();
    assertThat(content).doesNotContain("<img");
    assertThat(content).contains("&lt;img");
    assertThat(content).contains("&gt;");
    assertThat(content).contains("&#39;");
  }

  @Test
  public void testRenderContentExample_withNormalText_shouldRenderCorrectly() throws Exception {
    String normalText = "Hello World";

    MvcResult result =
        mockMvc
            .perform(
                get("/api/render-content")
                    .param("userInput", normalText)
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andReturn();

    String content = result.getResponse().getContentAsString();
    assertThat(content).contains("<h1>User Input:</h1>");
    assertThat(content).contains("<p>Hello World</p>");
  }

  @Test
  public void testRenderContentExample_withSpecialCharacters_shouldEscapeCorrectly()
      throws Exception {
    String specialChars = "Test & <test> \"quotes\" 'apostrophe'";

    MvcResult result =
        mockMvc
            .perform(
                get("/api/render-content")
                    .param("userInput", specialChars)
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andReturn();

    String content = result.getResponse().getContentAsString();
    assertThat(content).contains("&amp;");
    assertThat(content).contains("&lt;test&gt;");
    assertThat(content).contains("&quot;");
    assertThat(content).contains("&#39;");
  }
}
