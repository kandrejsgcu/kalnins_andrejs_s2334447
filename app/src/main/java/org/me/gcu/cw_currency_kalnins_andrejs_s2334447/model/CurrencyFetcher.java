package org.me.gcu.cw_currency_kalnins_andrejs_s2334447.model;

import android.util.Log;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.net.URL;
import java.net.URLConnection;


public class CurrencyFetcher {

    public CurrencyFeed fetchCurrencyData(String urlString) throws IOException {
      String xml = downloadXml(urlString);
      return parseCurrencyData(xml);
    }
    private String downloadXml(String urlString) throws IOException {
        Log.d("CurrencyFetcher", "Downloading XML from: " + urlString);

        URL url = new URL(urlString);
        URLConnection conn = url.openConnection();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
        );

        String line;

        String result = "";

        while ((line = reader.readLine()) != null) {
            result = result + line;
        }
        reader.close();

        int i = result.indexOf("<?");
        if (i != -1) {
            result = result.substring(i);
        }

        i = result.indexOf("</rss>");
        if (i != -1) {
            result = result.substring(0, i + 6);
        }

        return result;
    }

    private void parseTitleFields(CurrencyItem item) {
        String title = item.getTitle();
        if (title == null || !title.contains("/")) return;

        try {
            String[] parts = title.split("/");

            String left = parts[0].trim();
            int leftStart = left.lastIndexOf("(");
            int leftEnd = left.lastIndexOf(")");
            item.setBaseName(left.substring(0, leftStart).trim());
            item.setBaseCode(left.substring(leftStart + 1, leftEnd).trim());

            String right = parts[1].trim();
            int rightStart = right.lastIndexOf("(");
            int rightEnd = right.lastIndexOf(")");
            item.setTargetName(right.substring(0, rightStart).trim());
            item.setTargetCode(right.substring(rightStart + 1, rightEnd).trim());

        } catch (Exception e) {
            Log.e("Pull Parser", "Title parsing error: " + e);
        }
    }

    private void parseDescriptionFields(CurrencyItem item) {
        String desc = item.getDescription();
        if (desc == null) return;

        try {
            String[] parts = desc.split("=");
            String right = parts[1].trim();
            String rateStr = right.split(" ")[0];
            item.setRate(Double.parseDouble(rateStr));
        }
        catch (Exception e) {
            Log.e("Pull Parser", "Description parsing error: " + e);
        }
    }
    private CurrencyFeed parseCurrencyData(String dataToParse){

        CurrencyFeed feed = new CurrencyFeed();
        CurrencyItem currentItem = null;

        try {
            XmlPullParserFactory factory =
                    XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser xpp = factory.newPullParser();
            xpp.setInput(new StringReader(dataToParse));

            int eventType = xpp.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    if (xpp.getName().equalsIgnoreCase("item")) {
                        currentItem = new CurrencyItem();
                    } else if (currentItem != null) {
                        if (xpp.getName().equalsIgnoreCase("title")) {
                            currentItem.setTitle(xpp.nextText());
                        } else if (xpp.getName().equalsIgnoreCase("link")) {
                            currentItem.setLink(xpp.nextText());
                        } else if (xpp.getName().equalsIgnoreCase("guid")) {
                            currentItem.setGuid(xpp.nextText());
                        } else if (xpp.getName().equalsIgnoreCase("pubDate")) {
                            currentItem.setPubDate(xpp.nextText());
                        } else if (xpp.getName().equalsIgnoreCase("description")) {
                            currentItem.setDescription(xpp.nextText());
                        } else if (xpp.getName().equalsIgnoreCase("category")) {
                            currentItem.setCategory(xpp.nextText());
                        }
                    } else {
                        if (xpp.getName().equalsIgnoreCase("title")) {
                            feed.setFeedTitle(xpp.nextText());
                        } else if (xpp.getName().equalsIgnoreCase("link")) {
                            feed.setFeedLink(xpp.nextText());
                        } else if (xpp.getName().equalsIgnoreCase("description")) {
                            feed.setFeedDescription(xpp.nextText());
                        } else if (xpp.getName().equalsIgnoreCase("lastBuildDate")) {
                            feed.setFeedLastBuildDate(xpp.nextText());
                        }
                    }
                } else if (eventType == XmlPullParser.END_TAG) {
                    if (xpp.getName().equalsIgnoreCase("item") && currentItem != null) {
                        parseTitleFields(currentItem);
                        parseDescriptionFields(currentItem);
                        feed.addItem(currentItem);
                        currentItem = null;
                    }
                }
                eventType = xpp.next();
            }

        } catch (XmlPullParserException e) {
            Log.e("Parsing", "XmlPullParserException: " + e);
        } catch (IOException e) {
            Log.e("Parsing", "IOException: " + e);
        }
        return feed;
    }
}

