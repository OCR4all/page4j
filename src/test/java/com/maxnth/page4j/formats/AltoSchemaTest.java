package com.maxnth.page4j.formats;

import com.maxnth.page4j.model.Page;
import com.maxnth.page4j.pagexml.PageXml;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class AltoSchemaTest {

  static Stream<String> documents() throws Exception {
    return Stream.of(
            xmlFiles("coverage"), xmlFiles("fidelity"), xmlFiles("golden"), List.of("document.xml"))
        .flatMap(List::stream);
  }

  private static List<String> xmlFiles(String folder) throws Exception {
    URL url = AltoSchemaTest.class.getResource("/" + folder);
    Path root = Path.of(url.toURI());
    try (Stream<Path> files = Files.walk(root)) {
      return files
          .filter(p -> p.toString().endsWith(".xml"))
          .map(p -> folder + "/" + root.relativize(p).toString().replace('\\', '/'))
          .filter(name -> !name.startsWith("fidelity/lenient/"))
          .sorted()
          .toList();
    }
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("documents")
  void writtenAltoIsValidAgainstTheSchema(String document) throws Exception {
    Page page;
    try (InputStream in = AltoSchemaTest.class.getResourceAsStream("/" + document)) {
      page = PageXml.create().read(in).page();
    }
    AltoSchema.assertValid(AltoXml.create().write(page));
  }
}
