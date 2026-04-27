package fi.harjoitustyo.studyhub.ui;

import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JavaScript;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;

@Tag("div")
@JavaScript("https://cdn.quilljs.com/1.3.7/quill.min.js")
@StyleSheet("https://cdn.quilljs.com/1.3.7/quill.snow.css")
public class QuillEditor extends Composite<Div> {
    public QuillEditor() {
        Div editor = getContent();
        editor.setId("quill-editor");
        editor.setText("External Quill.js editor component");
        editor.setHeight("180px");
        editor.getElement().executeJs("""
                const el = this;
                const start = () => {
                  if (window.Quill && !el.__quill) {
                    el.__quill = new Quill(el, { theme: 'snow' });
                  } else if (!window.Quill) {
                    setTimeout(start, 150);
                  }
                };
                start();
                """);
    }
}
