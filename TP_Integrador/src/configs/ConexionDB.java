package configs;

import java.io.FileInputStream;
import java.io.IOException;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;

public class ConexionDB {

    private static String url;
    private static String user;
    private static String password;
    private static String driver;

    static {
        try (InputStream input =
                     new FileInputStream("src/resources/persistence.xml")) {

            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            DocumentBuilder builder =
                    factory.newDocumentBuilder();

            Document doc = builder.parse(input);

            NodeList properties =
                    doc.getElementsByTagName("property");

            for (int i = 0; i < properties.getLength(); i++) {
                Element property = (Element) properties.item(i);

                String name = property.getAttribute("name");
                String value = property.getAttribute("value");

                switch (name) {
                    case "db.url" -> url = value;
                    case "db.user" -> user = value;
                    case "db.password" -> password = value;
                    case "db.driver" -> driver = value;
                }
            }

            Class.forName(driver);

        } catch (ParserConfigurationException e) {
            System.out.println("Error configurando el parser XML.");

        } catch (SAXException e) {
            System.out.println("Formato inválido en persistence.xml.");

        } catch (IOException e) {
            System.out.println("Error leyendo persistence.xml.");

        } catch (ClassNotFoundException e) {
            System.out.println("Driver JDBC no encontrado.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}