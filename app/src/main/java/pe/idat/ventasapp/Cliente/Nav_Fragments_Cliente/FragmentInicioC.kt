package pe.idat.ventasapp.Cliente.Nav_Fragments_Cliente

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import pe.idat.ventasapp.Cliente.Bottom_Nav_Fragments_Cliente.FragmentCarritoC
import pe.idat.ventasapp.Cliente.Bottom_Nav_Fragments_Cliente.FragmentFavoritosC
import pe.idat.ventasapp.Cliente.Bottom_Nav_Fragments_Cliente.FragmentMisOrdenesC
import pe.idat.ventasapp.Cliente.Bottom_Nav_Fragments_Cliente.FragmentTiendaC
import pe.idat.ventasapp.R
import pe.idat.ventasapp.databinding.FragmentInicioCBinding

/*Contenedor estable para las secciones inferiores del cliente.*/
class FragmentInicioC : Fragment() {

    private var _binding: FragmentInicioCBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInicioCBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.bottomNavigationC.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.op_tienda_c -> FragmentTiendaC()
                R.id.op_favoritos_c -> FragmentFavoritosC()
                R.id.op_carrito_c -> FragmentCarritoC()
                R.id.op_mis_ordenes_c -> FragmentMisOrdenesC()
                else -> null
            }

            if (fragment == null) {
                false
            } else {
                mostrarSeccion(fragment)
                true
            }
        }

        if (childFragmentManager.findFragmentById(R.id.botomFragmentC) == null) {
            binding.bottomNavigationC.menu
                .findItem(R.id.op_tienda_c)
                .isChecked = true
            mostrarSeccion(FragmentTiendaC())
        }
    }

    private fun mostrarSeccion(fragment: Fragment) {
        if (!isAdded || childFragmentManager.isStateSaved) return

        val actual = childFragmentManager.findFragmentById(R.id.botomFragmentC)
        if (actual?.javaClass == fragment.javaClass) return

        childFragmentManager
            .beginTransaction()
            .setReorderingAllowed(true)
            .replace(R.id.botomFragmentC, fragment)
            .commit()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
