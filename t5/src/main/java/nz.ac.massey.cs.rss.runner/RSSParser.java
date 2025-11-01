package nz.ac.massey.cs.rss.runner;

import nz.ac.massey.cs.sdc.parsers.*;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBElement;
import javax.xml.bind.Unmarshaller;
import java.io.File;
import java.util.List;

public class RSSParser {
    public static void main(String[] args) {
        try {
            JAXBContext context = JAXBContext.newInstance("nz.ac.massey.cs.sdc.parsers");
            Unmarshaller unmarshaller = context.createUnmarshaller();

            File file = new File("media-technology.xml");
            System.out.println("Reading RSS feed from local file: " + file.getAbsolutePath());

            Object result = unmarshaller.unmarshal(file);
            Rss rss = (result instanceof JAXBElement) ?
                    ((JAXBElement<Rss>) result).getValue() : (Rss) result;

            RssChannel channel = rss.getChannel();
            List<RssItem> items = channel.getItem();

            System.out.println("Found " + items.size() + " items in RSS feed\n");

            for (RssItem item : items) {
                processRSSItem(item);
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void processRSSItem(RssItem item) {
        try {
            List<Object> parts = item.getTitleOrDescriptionOrLink();

            String title = null;
            String description = null;
            String link = null;
            String pubDate = null;

            for (Object part : parts) {
                if (part instanceof JAXBElement) {
                    JAXBElement<?> je = (JAXBElement<?>) part;
                    String name = je.getName().getLocalPart();
                    Object value = je.getValue();

                    switch (name) {
                        case "title":
                            title = value.toString();
                            break;
                        case "description":
                            description = value.toString();
                            break;
                        case "link":
                            link = value.toString();
                            break;
                        case "pubDate":
                            pubDate = value.toString();
                            break;
                    }
                }
            }

            System.out.println("title: " + (title != null ? title.trim() : "N/A"));
            System.out.println("description: " + (description != null ? description.trim() : "N/A"));
            System.out.println("link: " + (link != null ? link.trim() : "N/A"));

            if (pubDate != null) {
                System.out.println("pubDate: " + pubDate.trim());
            }

            System.out.println("----------------------------------------");

        } catch (Exception e) {
            System.err.println("Error processing item: " + e.getMessage());
        }
    }
}