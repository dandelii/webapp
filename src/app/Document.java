package app;

import java.util.ArrayList;

class Document {

    private String chapterTitle = "";
    private ArrayList<String> tags = new ArrayList<>();
    private String content = "";

    public Document() {} // default
    public Document(String title) { chapterTitle = title; }
    public Document(String title, ArrayList<String> tgs) { chapterTitle = title; tags = tgs; }
    public Document(String title, ArrayList<String> tgs, String c) { chapterTitle = title; tags = tgs; content = c; }

    public String getChapterTitle() { return chapterTitle; }
    public ArrayList<String> getTags() { return tags; }
    public String getContent() { return content; }

    public void setChapterTitle(String t) { chapterTitle = t; }
    public void setTags(ArrayList<String> t) { tags = t; }
    public void setContent(String c) { content = c; }

    public void addTag(String tag) { if (!(tags.contains(tag)) && (!(tag.isBlank()))) tags.add(tag); }
    public void removeTag(String tag) { if (tags.contains(tag)) tags.remove(tag); }
    public void clearTags() { tags.clear(); }

}