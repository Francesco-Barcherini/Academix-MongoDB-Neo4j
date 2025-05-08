def printAttributes(obj):
    """
    Print the attributes of an object.
    """
    for attr in dir(obj):
        if not attr.startswith("_") and not callable(getattr(obj, attr)):
            print(f"{attr}: {getattr(obj, attr)}")

def eidToId(eid):
    """
    Convert an EID to an ID.
    """
    return eid[7:]