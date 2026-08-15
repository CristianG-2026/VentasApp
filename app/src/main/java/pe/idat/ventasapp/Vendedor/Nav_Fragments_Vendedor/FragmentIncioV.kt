package pe.idat.ventasapp.Vendedor.Nav_Fragments_Vendedor

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.content.Intent
import android.view.ViewGroup
import pe.idat.ventasapp.R
import pe.idat.ventasapp.Vendedor.AgregarProductoActivity
import pe.idat.ventasapp.Vendedor.Botton_Nav_Fragments_Vendedor.FragmentMisProductosV
import pe.idat.ventasapp.Vendedor.Botton_Nav_Fragments_Vendedor.FragmentOrdenesV
import pe.idat.ventasapp.databinding.ActivityMainVendedorBinding
import pe.idat.ventasapp.databinding.FragmentIncioVBinding

class FragmentIncioV : Fragment() {

    private lateinit var binding : FragmentIncioVBinding
    private lateinit var mContext : Context

    override fun onAttach(context: Context) {
        mContext = context
        super.onAttach(context)
    }
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = FragmentIncioVBinding.inflate(inflater,container,false)

        binding.bottomNavigation.setOnItemSelectedListener {

            when (it.itemId) {
                R.id.op_mis_productos_v -> {
                    replaceFragment(FragmentMisProductosV())
                }

                R.id.op_mis_ordenes_v -> {
                    replaceFragment(FragmentOrdenesV())
                }
            }
                true

        }
        replaceFragment(FragmentMisProductosV())
        binding.bottomNavigation.selectedItemId = R.id.op_mis_productos_v

        binding.addFab.setOnClickListener {
            startActivity(Intent(mContext, AgregarProductoActivity::class.java))
        }

        return binding.root
    }

        private fun replaceFragment(fragment: Fragment) {
            parentFragmentManager
                .beginTransaction()
                .replace(R.id.botomFragment, fragment)
                .commit()
        }
}