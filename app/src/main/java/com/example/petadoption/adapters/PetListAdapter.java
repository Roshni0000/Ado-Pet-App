package com.example.petadoption.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.petadoption.R;
import com.example.petadoption.models.Pet;
import java.util.List;

public class PetListAdapter extends RecyclerView.Adapter<PetListAdapter.PetViewHolder> {

    private final List<Pet> petList;
    private final Context context;

    public PetListAdapter(Context context, List<Pet> petList) {
        this.context = context;
        this.petList = petList;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.list_item_pet, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        Pet pet = petList.get(position);
        holder.petName.setText(pet.name);
        holder.petDetails.setText(String.format("%s | %s", pet.species, pet.breed));
        holder.petImage.setImageResource(pet.imageUrl);

        // TODO: Implement click listener to navigate to details screen
        // holder.itemView.setOnClickListener(v -> {
        //     Intent intent = new Intent(context, DetailsActivity.class);
        //     intent.putExtra("petId", pet.id);
        //     context.startActivity(intent);
        // });
    }

    @Override
    public int getItemCount() {
        return petList.size();
    }

    public static class PetViewHolder extends RecyclerView.ViewHolder {
        ImageView petImage;
        TextView petName;
        TextView petDetails;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            petImage = itemView.findViewById(R.id.pet_image);
            petName = itemView.findViewById(R.id.pet_name);
            petDetails = itemView.findViewById(R.id.pet_details);
        }
    }
}
