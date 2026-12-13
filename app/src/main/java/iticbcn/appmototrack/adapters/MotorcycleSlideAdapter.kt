
package iticbcn.appmototrack.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import iticbcn.appmototrack.R
import iticbcn.appmototrack.models.Motorcycle

class MotorcycleSlideAdapter(
    private val motorcycles: List<Motorcycle>,
    private val onAddClick: () -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_MOTORCYCLE = 0
        private const val TYPE_ADD = 1
    }

    class SlideViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.imgMotorcycleSlide)
        val name: TextView = view.findViewById(R.id.tvMotorcycleName)
    }

    class AddViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val btnAdd: ImageButton = view.findViewById(R.id.btnAddMotorcycle)
    }

    override fun getItemViewType(position: Int): Int {
        return if (position == motorcycles.size) TYPE_ADD else TYPE_MOTORCYCLE
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {

        return if (viewType == TYPE_ADD) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_motorcycle_add, parent, false)

            AddViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_motorcycle_slide, parent, false)

            SlideViewHolder(view)
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {

        if (holder is SlideViewHolder) {
            val motorcycle = motorcycles[position]

            holder.name.text = motorcycle.name

            if (!motorcycle.imageUri.isNullOrEmpty()) {
                holder.image.setImageURI(Uri.parse(motorcycle.imageUri))
            } else {
                holder.image.setImageResource(R.drawable.r1_sample_img)
            }
        }

        if (holder is AddViewHolder) {
            holder.btnAdd.setOnClickListener {
                onAddClick()
            }
        }
    }

    override fun getItemCount(): Int {
        return motorcycles.size + 1
    }
}
