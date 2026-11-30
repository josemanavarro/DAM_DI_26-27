/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.iesalandalus.ejemploclasecomponente;

import java.awt.Component;
import java.beans.PropertyEditorSupport;

/**
 *
 * @author jose
 */
public class ModoFiltroPropertyEditor extends PropertyEditorSupport{
    
    private PanelModoFiltroEditor editorPanel;

    @Override
    public String[] getTags() {
        return new String[]{
            CampoFiltroBean.MODO_CONTIENE,
            CampoFiltroBean.MODO_EMPIEZA_POR,
            CampoFiltroBean.MODO_EXACTO,
            CampoFiltroBean.MODO_TERMINA_EN
        };
    }

    @Override
    public boolean supportsCustomEditor() {
        return true;
    }

    @Override
    public Component getCustomEditor() {
        if (editorPanel == null){
            editorPanel = new PanelModoFiltroEditor();
        }
        Object valorActual = getValue();
        if (valorActual != null){
            editorPanel.setModoSeleccionado(valorActual.toString());
        }
        return editorPanel;
    }

    @Override
    public Object getValue() {
        if (editorPanel != null)
            return editorPanel.getModoSeleccionado();
        Object val = super.getValue();
        return (val != null ? val : CampoFiltroBean.MODO_CONTIENE);
    }

    @Override
    public void setValue(Object value) {
        super.setValue(value);
        if (editorPanel != null && value != null){
            editorPanel.setModoSeleccionado(value.toString());
        }
    }
    
    @Override
    public void setAsText(String text) throws IllegalArgumentException {
        setValue(text); 
    }

    @Override
    public String getAsText() {
        Object val = super.getValue();
        return (val != null ? val.toString() : CampoFiltroBean.MODO_CONTIENE);
    }
    
    @Override
    public String getJavaInitializationString() {
        return "\" + getAsText() + \"";
    }
    
}
