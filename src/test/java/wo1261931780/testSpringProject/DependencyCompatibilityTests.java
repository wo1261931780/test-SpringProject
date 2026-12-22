package wo1261931780.testSpringProject;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.beetl.core.Configuration;
import org.beetl.core.GroupTemplate;
import org.beetl.core.Template;
import org.beetl.core.resource.StringTemplateResourceLoader;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import org.springframework.ai.template.st.StTemplateRenderer;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that forced BOM alignments work at runtime, not only during dependency resolution.
 */
class DependencyCompatibilityTests {

    record Sample(String name, List<Integer> values) {}

    @Test
    void jackson2FamilyWorksTogether() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        Sample input = new Sample("junw", List.of(1, 2, 3));
        String json = mapper.writeValueAsString(input);
        assertEquals(input, mapper.readValue(json, Sample.class));
    }

    @Test
    void springAiStringTemplateWorksWithManagedAntlr() {
        String rendered = StTemplateRenderer.builder().startDelimiterToken('{').endDelimiterToken('}').build()
                .apply("Hello {name}, welcome!", Map.of("name", "Junw"));
        assertEquals("Hello Junw, welcome!", rendered);
    }

    @Test
    void beetlTemplateWorksWithManagedAntlr() throws Exception {
        Configuration cfg = Configuration.defaultConfiguration();
        GroupTemplate group = new GroupTemplate(new StringTemplateResourceLoader(), cfg);
        try {
            Template template = group.getTemplate("Hello ${name}!");
            template.binding("name", "Beetl");
            String rendered = template.render();
            assertEquals("Hello Beetl!", rendered.trim());
        } finally {
            group.close();
        }
    }

    @Test
    void poiOoxmlRoundTripWithManagedVersion() throws Exception {
        byte[] bytes;
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            workbook.createSheet("deps").createRow(0).createCell(0).setCellValue("poi-ok");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            bytes = out.toByteArray();
        }
        try (var readBack = WorkbookFactory.create(new ByteArrayInputStream(bytes))) {
            assertEquals("poi-ok", readBack.getSheetAt(0).getRow(0).getCell(0).getStringCellValue());
        }
    }
}
