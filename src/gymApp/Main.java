package gymApp;

import java.util.List;
import java.util.Scanner;

import gymApp.dao.IRutinaDAO;
import gymApp.dao.IUsuarioDAO;
import gymApp.dao.impl.RutinaDAO;
import gymApp.dao.impl.UsuarioDAO;
import gymApp.model.Ejercicio;
import gymApp.model.Rutina;
import gymApp.model.Usuario;

public class Main {

	public static void main(String[] args) {

		Scanner sc = new Scanner(System.in);

		IUsuarioDAO usuarioDAO = new UsuarioDAO();
		IRutinaDAO rutinaDAO = new RutinaDAO();

		Usuario usuario = usuarioDAO.obtener();

		if (usuario == null) {
			System.out.println("Vamos a crear un usuario");

			System.out.println("Dime tu altura: ");
			double altura = leerDecimal(sc);

			System.out.println("Dime tu peso: ");
			double pesoUsuario = leerDecimal(sc);

			usuario = new Usuario(altura, pesoUsuario);
			usuarioDAO.guardar(usuario);
		} else {
			System.out.println("Bienvenido a la APP GYM");
		}

		int opcion = 0;

		do {
			System.out.println();
			System.out.println("----- Menu Principal -----");
			System.out.println("1 - Crear Rutina y agregar ejercicios");
			System.out.println("2 - Calcular calorias quemadas hoy(pasos + entreno)");
			System.out.println("3 - Ver perfil de usuario");
			System.out.println("4 - Ver rutina de un dia");
			System.out.println("5 - Ver todas las rutinas");
			System.out.println("6 - Eliminar rutina de un dia");
			System.out.println("7 - Salir");

			opcion = leerEntero(sc, 0);

			switch (opcion) {
			case 1: {
				System.out.println("Has elegido crear rutina.");
				System.out.println("Dime que dia es: ");
				String dia = leerTexto(sc);
				Rutina rutina = new Rutina(dia);

				System.out.println("Dime cuantos ejercicios vas a hacer: ");
				int num = leerEntero(sc, 1);

				for (int i = 0; i < num; i++) {

					System.out.println("Nombre ejercicio: ");
					String nombre = leerTexto(sc);

					System.out.println("Series: ");
					int series = leerEntero(sc, 1);

					System.out.println("Descanso entre series(minutos): ");
					double descanso = leerDecimal(sc);

					System.out.println("Repeticiones: ");
					int repeticiones = leerEntero(sc, 1);

					System.out.println("Peso: ");
					double peso = leerDecimal(sc);

					rutina.agregarEjercicio(new Ejercicio(nombre, series, repeticiones, peso, descanso));
				}

				if (rutinaDAO.guardar(rutina)) {
					System.out.println("Rutina guardada correctamente");
				} else {
					System.out.println("Error al guardar la rutina");
				}
				break;
			}

			case 2: {
				System.out.println("Has elegido calcular calorias.");
				System.out.println("Que dia quieres buscar: ");
				String diaBusqueda = leerTexto(sc);

				Rutina rutinaEncontrada = rutinaDAO.obtenerPorDia(diaBusqueda);

				if (rutinaEncontrada == null) {
					System.out.println("Primero tienes que crear una rutina");
				} else {
					System.out.println("Introduce los pasos del dia: ");
					int pasos = leerEntero(sc, 0);
					double totalCalorias = usuario.calcularCaloriasTotales(pasos,
							(int) rutinaEncontrada.getTiempoTotal(), rutinaEncontrada.getTotalSeries());
					System.out.printf("Tus calorias quemadas del dia: %.0f%n", totalCalorias);
				}
				break;
			}

			case 3:
				System.out.println("Tu perfil.");
				System.out.println("Altura: " + usuario.getAltura());
				System.out.println("Peso: " + usuario.getPesoUsuario());
				break;

			case 4: {
				System.out.println("De que dia quieres ver la rutina?");
				String diaVer = leerTexto(sc);

				Rutina rutinaDiaVer = rutinaDAO.obtenerPorDia(diaVer);

				if (rutinaDiaVer == null) {
					System.out.println("No tienes rutina ese dia " + diaVer);
				} else {
					rutinaDiaVer.mostrarRutina();
				}
				break;
			}

			case 5: {
				List<Rutina> rutinas = rutinaDAO.obtenerTodas();

				if (rutinas.isEmpty()) {
					System.out.println("Todavia no tienes rutinas");
				} else {
					for (Rutina r : rutinas) {
						r.mostrarRutina();
					}
				}
				break;
			}

			case 6: {
				System.out.println("De que dia quieres eliminar la rutina?");
				String diaEliminar = leerTexto(sc);

				if (rutinaDAO.eliminar(diaEliminar)) {
					System.out.println("Rutina eliminada");
				} else {
					System.out.println("No se ha eliminado ninguna rutina del dia " + diaEliminar);
				}
				break;
			}

			case 7:
				System.out.println("Hasta luego!!!!!!");
				break;

			default:
				System.out.println("Opcion no valida, intenta de nuevo.");
			}

		} while (opcion != 7);

		sc.close();
	}

	// Pide un numero entero hasta que sea valido y no menor que el minimo
	private static int leerEntero(Scanner sc, int minimo) {
		while (true) {
			try {
				int valor = Integer.parseInt(sc.nextLine().trim());
				if (valor >= minimo) {
					return valor;
				}
			} catch (NumberFormatException e) {
				// Se vuelve a pedir
			}
			System.out.println("Introduce un numero entero (minimo " + minimo + "):");
		}
	}

	// Admite coma o punto y no acepta negativos
	private static double leerDecimal(Scanner sc) {
		while (true) {
			try {
				double valor = Double.parseDouble(sc.nextLine().trim().replace(',', '.'));
				if (valor >= 0) {
					return valor;
				}
			} catch (NumberFormatException e) {
				// Se vuelve a pedir
			}
			System.out.println("Introduce un numero valido:");
		}
	}

	// No acepta texto vacio
	private static String leerTexto(Scanner sc) {
		while (true) {
			String texto = sc.nextLine().trim();
			if (!texto.isEmpty()) {
				return texto;
			}
			System.out.println("No puede estar vacio:");
		}
	}
}