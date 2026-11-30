/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package org.iesalandalus.ejemploclasecomponente;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.EventListener;
import java.util.EventObject;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Componente visual para filtrar
 * @author jose
 */
public class CampoFiltroBean extends JTextField implements Serializable{
    
    public static final String MODO_CONTIENE = "Contiene";
    public static final String MODO_EMPIEZA_POR = "Empieza por";
    public static final String MODO_TERMINA_EN = "Termina en";
    public static final String MODO_EXACTO = "Exacto";
    
    private String placeholder = "Escribe para filtrar (ESC Limpia)";
    private Color colorFiltroActivo = new Color(255, 250, 205);
    private String modoFiltro = MODO_CONTIENE;
    private boolean ignorarMayusculas = true;
    private int minimoCaracteres = 1;
    
    private Color colorFondoOriginal;
    
    private int[] columnasFiltro = new int[]{0,1};
    
    private transient List<FiltroCambiadoListener> listeners;

    public CampoFiltroBean(){
        super(15);
        this.colorFondoOriginal = getBackground();
        this.listeners = new ArrayList<>();
        inicializarComportamiento();
    }

    public int[] getColumnasFiltro() {
        return columnasFiltro;
    }

    public void setColumnasFiltro(int[] columnasFiltro) {
        this.columnasFiltro = (columnasFiltro != null) ? columnasFiltro : new int [0];
    }
    
    public int getColumasFiltro(int i){
        return this.columnasFiltro[i];
    }
    
    public void setColumnasFiltro (int i, int valor){
        this.columnasFiltro[i] = valor;
    } 
    
    public String getPlaceholder() {
        return placeholder;
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    public Color getColorFiltroActivo() {
        return colorFiltroActivo;
    }

    public void setColorFiltroActivo(Color colorFiltroActivo) {
        this.colorFiltroActivo = colorFiltroActivo;
        if (isFiltrando()){
            super.setBackground(colorFiltroActivo);
            repaint();
        }
    }

    public String getModoFiltro() {
        return modoFiltro;
    }

    public void setModoFiltro(String modoFiltro) {
        this.modoFiltro = modoFiltro;
    }

    public boolean isIgnorarMayusculas() {
        return ignorarMayusculas;
    }

    public void setIgnorarMayusculas(boolean ignorarMayusculas) {
        this.ignorarMayusculas = ignorarMayusculas;
    }

    public int getMinimoCaracteres() {
        return minimoCaracteres;
    }

    public void setMinimoCaracteres(int minimoCaracteres) {
        this.minimoCaracteres = minimoCaracteres;
    }

    private String getTextoLimpio(){
        String t = getText();
        return (t != null) ? t.trim() : "";
    }
    
    public boolean isFiltrando() {
        String texto = getTextoLimpio();
        return !texto.isBlank() && texto.length() >= minimoCaracteres;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty() 
                && !isFocusOwner()){
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            g2.setColor(Color.GRAY);
            g2.setFont(getFont().deriveFont(Font.ITALIC));
            Insets insets = getInsets();
            FontMetrics fm = g2.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholder, insets.left + 2, y);
            g2.dispose();
        }
    }
    
    public String construirExpresionRegular(){
        String texto = getTextoLimpio();
        if (texto.isEmpty() || texto.length() < minimoCaracteres)
            return "";
        
        String escapado = Pattern.quote(texto);
        String prefijo = ignorarMayusculas ? "(?i)" : "";
        
        return switch (modoFiltro != null ? modoFiltro : MODO_CONTIENE){
            case MODO_EMPIEZA_POR -> prefijo + "^" + escapado;
            case MODO_TERMINA_EN -> prefijo + escapado + "$";
            case MODO_EXACTO -> prefijo + "^" + escapado + "$";
            default -> prefijo + escapado;
        };
    }
    
    public void limpiarFiltro(){
        setText("");
    }
    
    public void procesarCambioTexto(){
        if (colorFondoOriginal == null)
            colorFondoOriginal = getBackground();
        
        boolean activo = isFiltrando();
        super.setBackground(activo ? colorFiltroActivo : colorFondoOriginal);
        repaint();
        String regex = construirExpresionRegular();
        
        notificarFiltroCambiado(new FiltroCambiadoEvent(this, getTextoLimpio(),regex,columnasFiltro));
    }
    
    private void inicializarComportamiento(){
        this.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                procesarCambioTexto();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                procesarCambioTexto();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                procesarCambioTexto();
            }
        });
        
        this.addKeyListener(new KeyAdapter(){
            @Override
            public void keyPressed(KeyEvent e){
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE){
                    limpiarFiltro();
                }
            }
        });
                
    }
    
    /**
     * Encapsula el evento
     */
    public static class FiltroCambiadoEvent extends EventObject {
        
        private final String textoFiltro;
        private final String expresionRegular;
        private final int[] columnasFiltro;
        
        public FiltroCambiadoEvent(Object source, String textoFiltro, String expresionRegular, int[] columnasFiltro) {
            super(source);
            this.columnasFiltro = columnasFiltro;
            this.textoFiltro = textoFiltro;
            this.expresionRegular = expresionRegular;            
        }
        
        public String getTextoFiltro(){
            return textoFiltro;
        }
        
        public String getExpresionRegular(){
            return expresionRegular;
        }
        
        public int[] getColumnasFiltro(){
            return columnasFiltro;
        }
        
        // TODO: Comentar esto bien
        public <M,I> RowFilter<M,I> crearRowFilter(){
            if (expresionRegular == null || expresionRegular.isEmpty()){
                return null;
            }
            if (expresionRegular != null && columnasFiltro.length > 0){
                return RowFilter.regexFilter(expresionRegular, columnasFiltro);
            }
            return RowFilter.regexFilter(expresionRegular);
        }
    }
    
    public interface FiltroCambiadoListener extends EventListener{
        void capturarFiltroCambiado(FiltroCambiadoEvent evt);
    }
    
    public void addFiltroCambiadoListener(FiltroCambiadoListener listener){
        if (listeners == null){
            listeners = new ArrayList<>();
        }
        if (listeners != null && !listeners.contains(listener)){
            listeners.add(listener);
        }
    }
    
    public void removeFiltroCambiadoListener(FiltroCambiadoListener listener){
        if (listeners != null){
            listeners.remove(listener);
        }
    }
    
    public void notificarFiltroCambiado(FiltroCambiadoEvent evt){
        if (listeners == null){
            return;
        }
        for (FiltroCambiadoListener listener : new ArrayList<>(listeners)){
            listener.capturarFiltroCambiado(evt);
        }
    }
    
    
}
