package com.impulsus.infrastructure.web;

import com.impulsus.infrastructure.web.dto.CategoryResponse;

import java.util.List;

public final class CategoryCatalog {

    private static final List<CategoryResponse> CATEGORIES = List.of(
            new CategoryResponse("habito-mentalidad", "Hábitos y Mentalidades", "fa-solid fa-seedling",
                    "Rutinas ancla y entrenamiento mental diario que construyen disciplina a través de pequeñas acciones constantes."),
            new CategoryResponse("proposito-carrera", "Propósito y Carrera", "fa-solid fa-book-open-reader",
                    "Objetivos profesionales, estudio técnico profundo, bootcamps y desarrollo de habilidades clave."),
            new CategoryResponse("vitalidad-cuerpo", "Vitalidad y Cuerpo", "fa-solid fa-dumbbell",
                    "Entrenamiento físico, ejercicio diario, deportes, artes marciales y cuidado activo de la salud corporal."),
            new CategoryResponse("hitos-vida", "Hitos de Vida", "fa-solid fa-signs-post",
                    "Metas trascendentales y de largo aliento que marcan un antes y un después personal."),
            new CategoryResponse("necesidades-inversion", "Necesidades e Inversión", "fa-solid fa-sack-dollar",
                    "Gastos prioritarios, compras indispensables para el bienestar o herramientas que sostienen tu día a día."),
            new CategoryResponse("esparcimiento-hobbies", "Esparcimiento y Hobbies", "fa-solid fa-masks-theater",
                    "Talleres artísticos, actividades creativas y tiempo libre con propósito."),
            new CategoryResponse("deseos-gustos", "Deseos y Gustos", "fa-solid fa-gift",
                    "Recompensas y compras no urgentes planificadas para disfrutar sin culpa."),
            new CategoryResponse("accion-transitoria", "Acción Transitoria", "fa-solid fa-bolt",
                    "Tareas puntuales, diligencias o imprevistos del día a día que se resuelven una vez y liberan espacio mental."));

    private CategoryCatalog() {
    }

    public static List<CategoryResponse> all() {
        return CATEGORIES;
    }
}
